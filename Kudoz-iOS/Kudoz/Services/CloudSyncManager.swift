import Foundation
#if canImport(FirebaseCore)
import FirebaseCore
#endif
#if canImport(FirebaseAuth)
import FirebaseAuth
#endif
#if canImport(FirebaseFirestore)
import FirebaseFirestore
#endif

public struct CloudAccountState: Equatable, Sendable {
    public var isSignedIn: Bool = false
    public var uid: String? = nil
    public var email: String? = nil
    public var isSyncing: Bool = false
    public var lastSyncMillis: Int64? = nil
    public var isConfigured: Bool = false

    public init(
        isSignedIn: Bool = false,
        uid: String? = nil,
        email: String? = nil,
        isSyncing: Bool = false,
        lastSyncMillis: Int64? = nil,
        isConfigured: Bool = false
    ) {
        self.isSignedIn = isSignedIn
        self.uid = uid
        self.email = email
        self.isSyncing = isSyncing
        self.lastSyncMillis = lastSyncMillis
        self.isConfigured = isConfigured
    }
}

public enum CloudSyncError: LocalizedError {
    case notConfigured
    case notSignedIn
    case operationFailed(String)

    public var errorDescription: String? {
        switch self {
        case .notConfigured:
            return "Firebase is not configured yet. Add GoogleService-Info.plist to your Xcode target to enable cloud sync."
        case .notSignedIn:
            return "Not signed in."
        case .operationFailed(let message):
            return message
        }
    }
}

@MainActor
public final class CloudSyncManager: ObservableObject {
    @Published public private(set) var accountState: CloudAccountState = CloudAccountState()

    #if canImport(FirebaseAuth)
    nonisolated(unsafe) private var authHandle: AuthStateDidChangeListenerHandle?
    #endif

    public init() {
        refreshConfigurationAndListener()
    }

    deinit {
        #if canImport(FirebaseAuth)
        if let handle = authHandle, FirebaseApp.app() != nil {
            Auth.auth().removeStateDidChangeListener(handle)
        }
        #endif
    }

    public func refreshConfigurationAndListener() {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth)
        let configured = FirebaseApp.app() != nil
        accountState.isConfigured = configured
        guard configured else { return }

        let currentUser = Auth.auth().currentUser
        accountState.isSignedIn = currentUser != nil
        accountState.uid = currentUser?.uid
        accountState.email = currentUser?.email

        if authHandle == nil {
            authHandle = Auth.auth().addStateDidChangeListener { [weak self] _, user in
                Task { @MainActor [weak self] in
                    guard let self else { return }
                    self.accountState.isSignedIn = user != nil
                    self.accountState.uid = user?.uid
                    self.accountState.email = user?.email
                }
            }
        }
        #else
        accountState.isConfigured = false
        #endif
    }

    public func signUp(email: String, password: String) async throws -> String {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth)
        guard FirebaseApp.app() != nil else { throw CloudSyncError.notConfigured }
        let result = try await Auth.auth().createUser(
            withEmail: email.trimmingCharacters(in: .whitespacesAndNewlines),
            password: password
        )
        return result.user.uid
        #else
        throw CloudSyncError.notConfigured
        #endif
    }

    public func signIn(email: String, password: String) async throws -> String {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth)
        guard FirebaseApp.app() != nil else { throw CloudSyncError.notConfigured }
        let result = try await Auth.auth().signIn(
            withEmail: email.trimmingCharacters(in: .whitespacesAndNewlines),
            password: password
        )
        return result.user.uid
        #else
        throw CloudSyncError.notConfigured
        #endif
    }

    public func sendPasswordReset(email: String) async throws {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth)
        guard FirebaseApp.app() != nil else { throw CloudSyncError.notConfigured }
        try await Auth.auth().sendPasswordReset(
            withEmail: email.trimmingCharacters(in: .whitespacesAndNewlines)
        )
        #else
        throw CloudSyncError.notConfigured
        #endif
    }

    public func signOut() {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth)
        if FirebaseApp.app() != nil {
            try? Auth.auth().signOut()
        }
        #endif
        let configured = accountState.isConfigured
        accountState = CloudAccountState(isConfigured: configured)
    }

    public func pushBackupToCloud(_ backup: KudozBackupData) async throws {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth) && canImport(FirebaseFirestore)
        guard FirebaseApp.app() != nil else { throw CloudSyncError.notConfigured }
        guard let user = Auth.auth().currentUser else { throw CloudSyncError.notSignedIn }

        let db = Firestore.firestore()
        let userDoc = db.collection("users").document(user.uid)

        accountState.isSyncing = true
        defer { accountState.isSyncing = false }

        let nowMs = Int64(Date().timeIntervalSince1970 * 1000)
        let safeEmail = String((user.email ?? "").prefix(254))
        try await userDoc.setData([
            "email": safeEmail,
            "updatedAt": nowMs
        ])

        var profileDocs: [String: [String: Any]] = [:]
        for p in backup.profiles where p.id > 0 {
            let trimmedName = p.name.trimmingCharacters(in: .whitespacesAndNewlines)
            let safeName = trimmedName.isEmpty ? "Child" : String(trimmedName.prefix(80))
            let safeAvatar = p.avatarEmoji.isEmpty ? "🦁" : String(p.avatarEmoji.prefix(16))
            let safeGoal = min(max(p.monthlyGoal, 10), 100_000)
            let safeReward = String(p.rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
            profileDocs[String(p.id)] = [
                "id": p.id,
                "name": safeName,
                "avatarEmoji": safeAvatar,
                "accentColorHex": p.accentColorHex,
                "monthlyGoal": safeGoal,
                "rewardTitle": safeReward,
                "createdAt": max(p.createdAt, 0)
            ]
        }
        try await syncSubcollection(db: db, parentDoc: userDoc, name: "profiles", desiredDocs: profileDocs)

        var entryDocs: [String: [String: Any]] = [:]
        for e in backup.entries where e.id > 0 && e.profileId > 0 && e.points != 0 {
            let trimmedTitle = e.title.trimmingCharacters(in: .whitespacesAndNewlines)
            let safeTitle = trimmedTitle.isEmpty ? "Entry" : String(trimmedTitle.prefix(120))
            let safePoints = min(max(e.points, -1000), 1000)
            let safeNotes = String(e.notes.trimmingCharacters(in: .whitespacesAndNewlines).prefix(1000))
            entryDocs[String(e.id)] = [
                "id": e.id,
                "profileId": e.profileId,
                "title": safeTitle,
                "points": safePoints,
                "notes": safeNotes,
                "timestamp": max(e.timestamp, 0)
            ]
        }
        try await syncSubcollection(db: db, parentDoc: userDoc, name: "entries", desiredDocs: entryDocs)

        var presetDocs: [String: [String: Any]] = [:]
        for pr in backup.presets where pr.id > 0 && pr.defaultPoints != 0 {
            let trimmedTitle = pr.title.trimmingCharacters(in: .whitespacesAndNewlines)
            let safeTitle = trimmedTitle.isEmpty ? "Habit" : String(trimmedTitle.prefix(120))
            let safePoints = min(max(pr.defaultPoints, -1000), 1000)
            let safeEmoji = pr.emoji.isEmpty ? "⭐" : String(pr.emoji.prefix(16))
            presetDocs[String(pr.id)] = [
                "id": pr.id,
                "title": safeTitle,
                "defaultPoints": safePoints,
                "emoji": safeEmoji
            ]
        }
        try await syncSubcollection(db: db, parentDoc: userDoc, name: "presets", desiredDocs: presetDocs)

        accountState.lastSyncMillis = Int64(Date().timeIntervalSince1970 * 1000)
        #else
        throw CloudSyncError.notConfigured
        #endif
    }

    public func pullBackupFromCloud() async throws -> KudozBackupData {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth) && canImport(FirebaseFirestore)
        guard FirebaseApp.app() != nil else { throw CloudSyncError.notConfigured }
        guard let user = Auth.auth().currentUser else { throw CloudSyncError.notSignedIn }

        let db = Firestore.firestore()
        let userDoc = db.collection("users").document(user.uid)

        accountState.isSyncing = true
        defer { accountState.isSyncing = false }

        let nowMs = Int64(Date().timeIntervalSince1970 * 1000)

        let profilesSnap = try await userDoc.collection("profiles").getDocuments()
        let profiles: [KidProfile] = profilesSnap.documents.compactMap { doc in
            let data = doc.data()
            guard let id = int64FromFirestore(data["id"]),
                  let name = data["name"] as? String else { return nil }
            return KidProfile(
                id: id,
                name: name,
                avatarEmoji: (data["avatarEmoji"] as? String) ?? "🦁",
                accentColorHex: int64FromFirestore(data["accentColorHex"]) ?? 0xFF4F46E5,
                monthlyGoal: Int(int64FromFirestore(data["monthlyGoal"]) ?? 100),
                rewardTitle: (data["rewardTitle"] as? String) ?? "",
                createdAt: int64FromFirestore(data["createdAt"]) ?? nowMs
            )
        }

        let entriesSnap = try await userDoc.collection("entries").getDocuments()
        let entries: [BehaviorEntry] = entriesSnap.documents.compactMap { doc in
            let data = doc.data()
            guard let id = int64FromFirestore(data["id"]),
                  let profileId = int64FromFirestore(data["profileId"]),
                  let title = data["title"] as? String,
                  let points = int64FromFirestore(data["points"]) else { return nil }
            return BehaviorEntry(
                id: id,
                profileId: profileId,
                title: title,
                points: Int(points),
                notes: (data["notes"] as? String) ?? "",
                timestamp: int64FromFirestore(data["timestamp"]) ?? nowMs
            )
        }

        let presetsSnap = try await userDoc.collection("presets").getDocuments()
        let presets: [BehaviorPreset] = presetsSnap.documents.compactMap { doc in
            let data = doc.data()
            guard let id = int64FromFirestore(data["id"]),
                  let title = data["title"] as? String,
                  let defaultPoints = int64FromFirestore(data["defaultPoints"]) else { return nil }
            return BehaviorPreset(
                id: id,
                title: title,
                defaultPoints: Int(defaultPoints),
                emoji: (data["emoji"] as? String) ?? "⭐"
            )
        }

        accountState.lastSyncMillis = Int64(Date().timeIntervalSince1970 * 1000)
        return KudozBackupData(profiles: profiles, entries: entries, presets: presets)
        #else
        throw CloudSyncError.notConfigured
        #endif
    }

    public func deleteAccountAndCloudData() async throws {
        #if canImport(FirebaseCore) && canImport(FirebaseAuth) && canImport(FirebaseFirestore)
        guard FirebaseApp.app() != nil else { throw CloudSyncError.notConfigured }
        guard let user = Auth.auth().currentUser else { throw CloudSyncError.notSignedIn }

        let db = Firestore.firestore()
        let userDoc = db.collection("users").document(user.uid)

        accountState.isSyncing = true
        defer { accountState.isSyncing = false }

        try await deleteAllInSubcollection(db: db, parentDoc: userDoc, name: "entries")
        try await deleteAllInSubcollection(db: db, parentDoc: userDoc, name: "profiles")
        try await deleteAllInSubcollection(db: db, parentDoc: userDoc, name: "presets")
        try await userDoc.delete()
        try await user.delete()

        accountState = CloudAccountState(isConfigured: true)
        #else
        throw CloudSyncError.notConfigured
        #endif
    }

    #if canImport(FirebaseFirestore)
    private func syncSubcollection(
        db: Firestore,
        parentDoc: DocumentReference,
        name: String,
        desiredDocs: [String: [String: Any]]
    ) async throws {
        let collection = parentDoc.collection(name)
        let snapshot = try await collection.getDocuments()
        let existingIds = Set(snapshot.documents.map(\.documentID))
        let desiredIds = Set(desiredDocs.keys)
        let idsToDelete = Array(existingIds.subtracting(desiredIds))

        let writePairs = Array(desiredDocs)
        for chunkStart in stride(from: 0, to: writePairs.count, by: 400) {
            let chunkEnd = min(chunkStart + 400, writePairs.count)
            let batch = db.batch()
            for (docId, payload) in writePairs[chunkStart..<chunkEnd] {
                batch.setData(payload, forDocument: collection.document(docId))
            }
            try await batch.commit()
        }

        for chunkStart in stride(from: 0, to: idsToDelete.count, by: 400) {
            let chunkEnd = min(chunkStart + 400, idsToDelete.count)
            let batch = db.batch()
            for docId in idsToDelete[chunkStart..<chunkEnd] {
                batch.deleteDocument(collection.document(docId))
            }
            try await batch.commit()
        }
    }

    private func deleteAllInSubcollection(
        db: Firestore,
        parentDoc: DocumentReference,
        name: String
    ) async throws {
        let snapshot = try await parentDoc.collection(name).getDocuments()
        let docs = snapshot.documents
        for chunkStart in stride(from: 0, to: docs.count, by: 400) {
            let chunkEnd = min(chunkStart + 400, docs.count)
            let batch = db.batch()
            for doc in docs[chunkStart..<chunkEnd] {
                batch.deleteDocument(doc.reference)
            }
            try await batch.commit()
        }
    }

    private func int64FromFirestore(_ value: Any?) -> Int64? {
        if let v = value as? Int64 { return v }
        if let v = value as? Int { return Int64(v) }
        if let v = value as? NSNumber { return v.int64Value }
        return nil
    }
    #endif
}
