import Combine
import Foundation

public enum EntryFilter: String, CaseIterable, Identifiable {
    case all = "All"
    case good = "⭐ Stars (+)"
    case unwanted = "⚡ Zaps (-)"

    public var id: String { rawValue }
}

@MainActor
public final class KudozViewModel: ObservableObject {
    @Published public private(set) var profiles: [KidProfile] = []
    @Published public private(set) var selectedProfile: KidProfile?
    @Published public private(set) var currentMonth: YearMonthValue = .now()
    @Published public private(set) var reportMonth: YearMonthValue = .now()
    @Published public private(set) var currentMonthSummary: MonthlySummary?
    @Published public private(set) var reportMonthSummary: MonthlySummary?
    @Published public private(set) var profileNetScoresThisMonth: [Int64: Int] = [:]
    @Published public private(set) var presets: [BehaviorPreset] = []
    @Published public var homeFilter: EntryFilter = .all
    @Published public private(set) var isParentPinEnabled: Bool = false
    @Published public private(set) var isParentUnlocked: Bool = true
    @Published public private(set) var cloudAccount: CloudAccountState = CloudAccountState()
    @Published public private(set) var isLoading: Bool = true

    private var selectedProfileId: Int64?
    private var sessionUnlocked: Bool

    private let store: KudozStore
    private let pinPreferences: PinPreferences
    private let cloudSyncManager: CloudSyncManager
    private var cancellables: Set<AnyCancellable> = []

    public init(
        store: KudozStore? = nil,
        pinPreferences: PinPreferences? = nil,
        cloudSyncManager: CloudSyncManager? = nil
    ) {
        let resolvedStore = store ?? KudozStore()
        let resolvedPinPrefs = pinPreferences ?? PinPreferences()
        let resolvedCloud = cloudSyncManager ?? CloudSyncManager()

        self.store = resolvedStore
        self.pinPreferences = resolvedPinPrefs
        self.cloudSyncManager = resolvedCloud
        self.sessionUnlocked = !resolvedPinPrefs.isPinEnabled

        bindStores()
        resolvedStore.ensureDefaultDataSeeded()
        recomputeState()
        self.isLoading = false
    }

    public var filteredHomeEntries: [BehaviorEntry] {
        let all = currentMonthSummary?.entries ?? []
        switch homeFilter {
        case .all:
            return all
        case .good:
            return all.filter { $0.points > 0 }
        case .unwanted:
            return all.filter { $0.points < 0 }
        }
    }

    private func bindStores() {
        store.$profiles
            .combineLatest(store.$entries, store.$presets)
            .sink { [weak self] _, _, _ in
                Task { @MainActor [weak self] in
                    self?.recomputeState()
                }
            }
            .store(in: &cancellables)

        pinPreferences.$isPinEnabled
            .sink { [weak self] _ in
                Task { @MainActor [weak self] in
                    self?.recomputeLockState()
                }
            }
            .store(in: &cancellables)

        cloudSyncManager.$accountState
            .sink { [weak self] state in
                Task { @MainActor [weak self] in
                    self?.cloudAccount = state
                }
            }
            .store(in: &cancellables)
    }

    private func recomputeLockState() {
        isParentPinEnabled = pinPreferences.isPinEnabled
        isParentUnlocked = !pinPreferences.isPinEnabled || sessionUnlocked
    }

    private func recomputeState() {
        profiles = store.profiles
        presets = store.presets
        selectedProfile = profiles.first(where: { $0.id == selectedProfileId }) ?? profiles.first

        let allCurrentEntries = store.allEntriesForMonth(currentMonth)
        var scoreMap: [Int64: Int] = [:]
        for entry in allCurrentEntries {
            scoreMap[entry.profileId, default: 0] += entry.points
        }
        profileNetScoresThisMonth = scoreMap

        if let profile = selectedProfile {
            let currentEntries = store.entriesForMonth(profileId: profile.id, yearMonth: currentMonth)
            let reportEntries = store.entriesForMonth(profileId: profile.id, yearMonth: reportMonth)
            currentMonthSummary = MonthlySummary(yearMonth: currentMonth, profile: profile, entries: currentEntries)
            reportMonthSummary = MonthlySummary(yearMonth: reportMonth, profile: profile, entries: reportEntries)
        } else {
            currentMonthSummary = nil
            reportMonthSummary = nil
        }

        recomputeLockState()
        cloudAccount = cloudSyncManager.accountState
    }

    // MARK: - Parent PIN & Biometric Controls
    public var canUseBiometrics: Bool { pinPreferences.canUseBiometrics }
    public var biometricDisplayName: String { pinPreferences.biometricDisplayName }
    public var isBiometricsEnabled: Bool { pinPreferences.isBiometricsEnabled }

    public func setBiometricsEnabled(_ enabled: Bool) {
        pinPreferences.setBiometricsEnabled(enabled)
        objectWillChange.send()
    }

    public func setParentPin(_ pin: String) {
        pinPreferences.setPin(pin)
        sessionUnlocked = true
        recomputeLockState()
    }

    public func verifyAndUnlockParent(_ pin: String) -> PinVerificationResult {
        let result = pinPreferences.verifyPin(pin)
        if result == .success {
            sessionUnlocked = true
            recomputeLockState()
        }
        return result
    }

    public func unlockWithBiometrics() async -> Bool {
        let ok = await pinPreferences.authenticateWithBiometrics()
        if ok {
            sessionUnlocked = true
            recomputeLockState()
        }
        return ok
    }

    public func lockParentMode() {
        if pinPreferences.isPinEnabled {
            sessionUnlocked = false
            recomputeLockState()
        }
    }

    public func disableParentPin() {
        pinPreferences.disablePin()
        sessionUnlocked = true
        recomputeLockState()
    }

    // MARK: - Cloud Account & Sync Controls
    public func refreshCloudState() {
        cloudSyncManager.refreshConfigurationAndListener()
    }

    public func signUpAndSync(email: String, password: String) async -> Result<String, Error> {
        do {
            _ = try await cloudSyncManager.signUp(email: email, password: password)
            let snapshot = store.backupSnapshot()
            try await cloudSyncManager.pushBackupToCloud(snapshot)
            return .success("Account linked & synced to cloud!")
        } catch {
            return .failure(error)
        }
    }

    public func signInAndSync(email: String, password: String) async -> Result<String, Error> {
        do {
            _ = try await cloudSyncManager.signIn(email: email, password: password)
            let cloudData = try await cloudSyncManager.pullBackupFromCloud()
            if !cloudData.profiles.isEmpty {
                store.replaceAllData(cloudData)
                return .success("Signed in & restored \(cloudData.profiles.count) child profile(s)!")
            } else {
                let localSnapshot = store.backupSnapshot()
                if !localSnapshot.profiles.isEmpty {
                    try await cloudSyncManager.pushBackupToCloud(localSnapshot)
                }
                return .success("Signed in & synced!")
            }
        } catch {
            return .failure(error)
        }
    }

    public func sendPasswordReset(email: String) async -> Result<Void, Error> {
        do {
            try await cloudSyncManager.sendPasswordReset(email: email)
            return .success(())
        } catch {
            return .failure(error)
        }
    }

    public func pushToCloudNow() async -> Result<String, Error> {
        do {
            let snapshot = store.backupSnapshot()
            try await cloudSyncManager.pushBackupToCloud(snapshot)
            return .success("Cloud backup updated!")
        } catch {
            return .failure(error)
        }
    }

    public func pullFromCloudNow() async -> Result<String, Error> {
        do {
            let data = try await cloudSyncManager.pullBackupFromCloud()
            if data.profiles.isEmpty && data.entries.isEmpty {
                return .success("No cloud data found yet.")
            } else {
                store.replaceAllData(data)
                return .success("Restored \(data.profiles.count) profile(s) & \(data.entries.count) entries from cloud!")
            }
        } catch {
            return .failure(error)
        }
    }

    public func signOutCloud() {
        cloudSyncManager.signOut()
    }

    public func deleteCloudAccount() async -> Result<String, Error> {
        do {
            try await cloudSyncManager.deleteAccountAndCloudData()
            return .success("Cloud account & cloud data permanently deleted.")
        } catch {
            return .failure(error)
        }
    }

    private func triggerAutoCloudSync() {
        guard cloudSyncManager.accountState.isSignedIn else { return }
        let snapshot = store.backupSnapshot()
        Task {
            try? await cloudSyncManager.pushBackupToCloud(snapshot)
        }
    }

    // MARK: - Export & Import
    public func buildCsvExport() -> String {
        let snapshot = store.backupSnapshot()
        return DataExporter.buildCsv(profiles: snapshot.profiles, entries: snapshot.entries)
    }

    public func buildJsonBackup() throws -> String {
        let snapshot = store.backupSnapshot()
        return try DataExporter.buildBackupJson(
            profiles: snapshot.profiles,
            entries: snapshot.entries,
            presets: snapshot.presets
        )
    }

    public func importBackupJson(_ jsonString: String) -> Result<String, Error> {
        do {
            let parsed = try DataExporter.parseBackupJson(jsonString)
            store.replaceAllData(parsed)
            triggerAutoCloudSync()
            return .success("Restored \(parsed.profiles.count) profile(s) & \(parsed.entries.count) entries!")
        } catch {
            return .failure(error)
        }
    }

    // MARK: - Profiles & Entries
    public func selectProfile(_ profileId: Int64) {
        selectedProfileId = profileId
        recomputeState()
    }

    public func setHomeFilter(_ filter: EntryFilter) {
        homeFilter = filter
    }

    public func previousReportMonth() {
        reportMonth = reportMonth.minusMonths(1)
        recomputeState()
    }

    public func nextReportMonth() {
        let next = reportMonth.plusMonths(1)
        if next <= YearMonthValue.now() {
            reportMonth = next
            recomputeState()
        }
    }

    public func addProfile(
        name: String,
        avatarEmoji: String,
        accentColorHex: Int64,
        monthlyGoal: Int,
        rewardTitle: String
    ) {
        let trimmed = String(name.trimmingCharacters(in: .whitespacesAndNewlines).prefix(80))
        guard !trimmed.isEmpty else { return }
        let safeGoal = min(max(monthlyGoal, 10), 100_000)
        let safeReward = String(rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
        let newId = store.addProfile(
            KidProfile(
                name: trimmed,
                avatarEmoji: avatarEmoji,
                accentColorHex: accentColorHex,
                monthlyGoal: safeGoal,
                rewardTitle: safeReward
            )
        )
        selectedProfileId = newId
        recomputeState()
        triggerAutoCloudSync()
    }

    public func updateProfile(_ profile: KidProfile) {
        let trimmed = String(profile.name.trimmingCharacters(in: .whitespacesAndNewlines).prefix(80))
        guard !trimmed.isEmpty else { return }
        var updated = profile
        updated.name = trimmed
        updated.monthlyGoal = min(max(profile.monthlyGoal, 10), 100_000)
        updated.rewardTitle = String(profile.rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
        store.updateProfile(updated)
        triggerAutoCloudSync()
    }

    public func deleteProfile(_ profile: KidProfile) {
        store.deleteProfile(profile)
        if selectedProfileId == profile.id {
            selectedProfileId = nil
        }
        recomputeState()
        triggerAutoCloudSync()
    }

    public func addEntry(
        title: String,
        points: Int,
        notes: String,
        timestamp: Int64 = Int64(Date().timeIntervalSince1970 * 1000)
    ) {
        guard let profileId = selectedProfile?.id else { return }
        let trimmed = String(title.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
        let safePoints = min(max(points, -1000), 1000)
        guard !trimmed.isEmpty, safePoints != 0 else { return }
        store.addEntry(
            BehaviorEntry(
                profileId: profileId,
                title: trimmed,
                points: safePoints,
                notes: String(notes.trimmingCharacters(in: .whitespacesAndNewlines).prefix(1000)),
                timestamp: max(timestamp, 0)
            )
        )
        triggerAutoCloudSync()
    }

    public func updateEntry(_ entry: BehaviorEntry) {
        let trimmed = String(entry.title.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
        let safePoints = min(max(entry.points, -1000), 1000)
        guard !trimmed.isEmpty, safePoints != 0 else { return }
        var updated = entry
        updated.title = trimmed
        updated.points = safePoints
        updated.notes = String(entry.notes.trimmingCharacters(in: .whitespacesAndNewlines).prefix(1000))
        updated.timestamp = max(entry.timestamp, 0)
        store.updateEntry(updated)
        triggerAutoCloudSync()
    }

    public func deleteEntry(_ entry: BehaviorEntry) {
        store.deleteEntry(entry)
        triggerAutoCloudSync()
    }

    public func addPreset(title: String, defaultPoints: Int, emoji: String) {
        let trimmed = String(title.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
        let safePoints = min(max(defaultPoints, -1000), 1000)
        guard !trimmed.isEmpty, safePoints != 0 else { return }
        let cleanEmoji = String(emoji.trimmingCharacters(in: .whitespacesAndNewlines).prefix(16))
        let resolvedEmoji = cleanEmoji.isEmpty ? (safePoints > 0 ? "⭐" : "⚡") : cleanEmoji
        store.addPreset(
            BehaviorPreset(
                title: trimmed,
                defaultPoints: safePoints,
                emoji: resolvedEmoji
            )
        )
        triggerAutoCloudSync()
    }

    public func deletePreset(_ preset: BehaviorPreset) {
        store.deletePreset(preset)
        triggerAutoCloudSync()
    }
}
