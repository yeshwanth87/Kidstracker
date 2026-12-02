import Foundation

@MainActor
public final class KudozStore: ObservableObject {
    private struct PersistedState: Codable {
        var profiles: [KidProfile]
        var entries: [BehaviorEntry]
        var presets: [BehaviorPreset]
        var nextProfileId: Int64
        var nextEntryId: Int64
        var nextPresetId: Int64
    }

    @Published public private(set) var profiles: [KidProfile] = []
    @Published public private(set) var entries: [BehaviorEntry] = []
    @Published public private(set) var presets: [BehaviorPreset] = []

    private var nextProfileId: Int64 = 1
    private var nextEntryId: Int64 = 1
    private var nextPresetId: Int64 = 1

    private let fileURL: URL

    public init(storageURL: URL? = nil) {
        if let storageURL {
            self.fileURL = storageURL
        } else {
            let appSupport = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first
                ?? FileManager.default.temporaryDirectory
            let folder = appSupport.appendingPathComponent("Kudoz", isDirectory: true)
            try? FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            self.fileURL = folder.appendingPathComponent("kudoz_data.json")
        }
        load()
    }

    public func ensureDefaultDataSeeded() {
        var changed = false

        if presets.isEmpty {
            for preset in DefaultPresets.initialList {
                var p = preset
                p.id = nextPresetId
                nextPresetId += 1
                presets.append(p)
            }
            changed = true
        }

        if profiles.isEmpty {
            let nowMs = Int64(Date().timeIntervalSince1970 * 1000)
            let leoId = nextProfileId
            nextProfileId += 1
            profiles.append(
                KidProfile(
                    id: leoId,
                    name: "Leo",
                    avatarEmoji: "🦁",
                    accentColorHex: 0xFF4F46E5,
                    monthlyGoal: 50,
                    rewardTitle: "Weekend Trip to the Zoo",
                    createdAt: nowMs
                )
            )
            entries.append(
                BehaviorEntry(
                    id: allocateEntryId(),
                    profileId: leoId,
                    title: "Cleaned bedroom & toys",
                    points: 5,
                    notes: "Great job tidying up!",
                    timestamp: nowMs - 86_400_000
                )
            )
            entries.append(
                BehaviorEntry(
                    id: allocateEntryId(),
                    profileId: leoId,
                    title: "Helped set the dinner table",
                    points: 3,
                    notes: "Very helpful!",
                    timestamp: nowMs - (86_400_000 * 2)
                )
            )
            changed = true
        }

        if changed {
            sortAndPersist()
        }
    }

    public func entriesForMonth(profileId: Int64, yearMonth: YearMonthValue) -> [BehaviorEntry] {
        let range = yearMonth.epochRangeMillis()
        return entries
            .filter { $0.profileId == profileId && $0.timestamp >= range.start && $0.timestamp < range.end }
            .sorted { $0.timestamp > $1.timestamp }
    }

    public func allEntriesForMonth(_ yearMonth: YearMonthValue) -> [BehaviorEntry] {
        let range = yearMonth.epochRangeMillis()
        return entries
            .filter { $0.timestamp >= range.start && $0.timestamp < range.end }
            .sorted { $0.timestamp > $1.timestamp }
    }

    public func backupSnapshot() -> KudozBackupData {
        KudozBackupData(profiles: profiles, entries: entries, presets: presets)
    }

    public func replaceAllData(_ backup: KudozBackupData) {
        var assignedProfiles: [KidProfile] = []
        var idRemap: [Int64: Int64] = [:]
        var maxPid: Int64 = 0

        for profile in backup.profiles {
            var updated = profile
            if updated.id <= 0 {
                maxPid += 1
                updated.id = maxPid
            } else {
                maxPid = max(maxPid, updated.id)
            }
            idRemap[profile.id] = updated.id
            assignedProfiles.append(updated)
        }

        var maxEid: Int64 = 0
        var assignedEntries: [BehaviorEntry] = []
        for entry in backup.entries {
            var updated = entry
            if let mappedPid = idRemap[entry.profileId] {
                updated.profileId = mappedPid
            }
            if updated.id <= 0 {
                maxEid += 1
                updated.id = maxEid
            } else {
                maxEid = max(maxEid, updated.id)
            }
            assignedEntries.append(updated)
        }

        var maxPrId: Int64 = 0
        var assignedPresets: [BehaviorPreset] = []
        for preset in backup.presets {
            var updated = preset
            if updated.id <= 0 {
                maxPrId += 1
                updated.id = maxPrId
            } else {
                maxPrId = max(maxPrId, updated.id)
            }
            assignedPresets.append(updated)
        }

        self.profiles = assignedProfiles
        self.entries = assignedEntries
        self.presets = assignedPresets
        self.nextProfileId = max(maxPid + 1, 1)
        self.nextEntryId = max(maxEid + 1, 1)
        self.nextPresetId = max(maxPrId + 1, 1)
        sortAndPersist()
    }

    @discardableResult
    public func addProfile(_ profile: KidProfile) -> Int64 {
        var newProfile = profile
        if newProfile.id <= 0 {
            newProfile.id = nextProfileId
            nextProfileId += 1
        } else {
            nextProfileId = max(nextProfileId, newProfile.id + 1)
        }
        profiles.append(newProfile)
        sortAndPersist()
        return newProfile.id
    }

    public func updateProfile(_ profile: KidProfile) {
        guard let idx = profiles.firstIndex(where: { $0.id == profile.id }) else { return }
        profiles[idx] = profile
        sortAndPersist()
    }

    public func deleteProfile(_ profile: KidProfile) {
        profiles.removeAll { $0.id == profile.id }
        entries.removeAll { $0.profileId == profile.id }
        sortAndPersist()
    }

    @discardableResult
    public func addEntry(_ entry: BehaviorEntry) -> Int64 {
        var newEntry = entry
        if newEntry.id <= 0 {
            newEntry.id = allocateEntryId()
        } else {
            nextEntryId = max(nextEntryId, newEntry.id + 1)
        }
        entries.append(newEntry)
        sortAndPersist()
        return newEntry.id
    }

    public func updateEntry(_ entry: BehaviorEntry) {
        guard let idx = entries.firstIndex(where: { $0.id == entry.id }) else { return }
        entries[idx] = entry
        sortAndPersist()
    }

    public func deleteEntry(_ entry: BehaviorEntry) {
        entries.removeAll { $0.id == entry.id }
        sortAndPersist()
    }

    @discardableResult
    public func addPreset(_ preset: BehaviorPreset) -> Int64 {
        var newPreset = preset
        if newPreset.id <= 0 {
            newPreset.id = nextPresetId
            nextPresetId += 1
        } else {
            nextPresetId = max(nextPresetId, newPreset.id + 1)
        }
        presets.append(newPreset)
        sortAndPersist()
        return newPreset.id
    }

    public func deletePreset(_ preset: BehaviorPreset) {
        presets.removeAll { $0.id == preset.id }
        sortAndPersist()
    }

    private func allocateEntryId() -> Int64 {
        let id = nextEntryId
        nextEntryId += 1
        return id
    }

    private func sortAndPersist() {
        profiles.sort { $0.createdAt < $1.createdAt }
        entries.sort { $0.timestamp > $1.timestamp }
        presets.sort {
            if $0.isPositive != $1.isPositive {
                return $0.isPositive && !$1.isPositive
            }
            return $0.title.localizedCaseInsensitiveCompare($1.title) == .orderedAscending
        }
        persist()
    }

    private func load() {
        guard let data = try? Data(contentsOf: fileURL),
              let state = try? JSONDecoder().decode(PersistedState.self, from: data) else {
            return
        }
        profiles = state.profiles
        entries = state.entries
        presets = state.presets
        nextProfileId = max(state.nextProfileId, (profiles.map(\.id).max() ?? 0) + 1)
        nextEntryId = max(state.nextEntryId, (entries.map(\.id).max() ?? 0) + 1)
        nextPresetId = max(state.nextPresetId, (presets.map(\.id).max() ?? 0) + 1)
    }

    private func persist() {
        let state = PersistedState(
            profiles: profiles,
            entries: entries,
            presets: presets,
            nextProfileId: nextProfileId,
            nextEntryId: nextEntryId,
            nextPresetId: nextPresetId
        )
        guard let data = try? JSONEncoder().encode(state) else { return }
        try? data.write(to: fileURL, options: [.atomic, .completeFileProtection])
    }
}
