import Foundation

public struct KudozBackupData: Codable, Equatable, Sendable {
    public var schemaVersion: Int?
    public var exportedAt: Int64?
    public var profiles: [KidProfile]
    public var entries: [BehaviorEntry]
    public var presets: [BehaviorPreset]

    public init(
        schemaVersion: Int? = 1,
        exportedAt: Int64? = nil,
        profiles: [KidProfile],
        entries: [BehaviorEntry],
        presets: [BehaviorPreset]
    ) {
        self.schemaVersion = schemaVersion
        self.exportedAt = exportedAt
        self.profiles = profiles
        self.entries = entries
        self.presets = presets
    }
}

public enum DataExporterError: LocalizedError {
    case invalidJsonFormat

    public var errorDescription: String? {
        switch self {
        case .invalidJsonFormat:
            return "Invalid Kudoz backup JSON file."
        }
    }
}

public enum DataExporter {
    private static let dateFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "yyyy-MM-dd"
        return f
    }()

    private static let timeFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "HH:mm"
        return f
    }()

    public static func buildCsv(profiles: [KidProfile], entries: [BehaviorEntry]) -> String {
        let profileMap = Dictionary(uniqueKeysWithValues: profiles.map { ($0.id, $0) })
        var lines: [String] = ["Date,Time,Child Name,Type,Behavior,Stars/Zaps,Notes"]

        let sorted = entries.sorted { $0.timestamp > $1.timestamp }
        for entry in sorted {
            let date = Date(timeIntervalSince1970: TimeInterval(entry.timestamp) / 1000.0)
            let dateStr = dateFormatter.string(from: date)
            let timeStr = timeFormatter.string(from: date)
            let childName = profileMap[entry.profileId]?.name ?? "Unknown"
            let typeStr = entry.points >= 0 ? "Star (+)" : "Zap (-)"

            let row = [
                csvEscape(dateStr),
                csvEscape(timeStr),
                csvEscape(childName),
                csvEscape(typeStr),
                csvEscape(entry.title),
                String(entry.points),
                csvEscape(entry.notes)
            ].joined(separator: ",")
            lines.append(row)
        }
        return lines.joined(separator: "\n") + "\n"
    }

    public static func buildBackupJson(
        profiles: [KidProfile],
        entries: [BehaviorEntry],
        presets: [BehaviorPreset]
    ) throws -> String {
        let payload = KudozBackupData(
            schemaVersion: 1,
            exportedAt: Int64(Date().timeIntervalSince1970 * 1000),
            profiles: profiles,
            entries: entries,
            presets: presets
        )
        let encoder = JSONEncoder()
        encoder.outputFormatting = [.prettyPrinted, .sortedKeys]
        let data = try encoder.encode(payload)
        guard let str = String(data: data, encoding: .utf8) else {
            throw DataExporterError.invalidJsonFormat
        }
        return str
    }

    public static func parseBackupJson(_ jsonString: String) throws -> KudozBackupData {
        guard let data = jsonString.data(using: .utf8),
              let raw = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            throw DataExporterError.invalidJsonFormat
        }

        let nowMs = Int64(Date().timeIntervalSince1970 * 1000)

        let rawProfiles = raw["profiles"] as? [[String: Any]] ?? []
        let profiles: [KidProfile] = try rawProfiles.map { obj in
            guard let name = obj["name"] as? String else {
                throw DataExporterError.invalidJsonFormat
            }
            return KidProfile(
                id: int64Value(obj["id"]) ?? 0,
                name: name,
                avatarEmoji: (obj["avatarEmoji"] as? String) ?? "🦁",
                accentColorHex: int64Value(obj["accentColorHex"]) ?? 0xFF4F46E5,
                monthlyGoal: intValue(obj["monthlyGoal"]) ?? 100,
                rewardTitle: (obj["rewardTitle"] as? String) ?? "",
                createdAt: int64Value(obj["createdAt"]) ?? nowMs
            )
        }

        let rawEntries = raw["entries"] as? [[String: Any]] ?? []
        let entries: [BehaviorEntry] = try rawEntries.map { obj in
            guard let profileId = int64Value(obj["profileId"]),
                  let title = obj["title"] as? String,
                  let points = intValue(obj["points"]) else {
                throw DataExporterError.invalidJsonFormat
            }
            return BehaviorEntry(
                id: int64Value(obj["id"]) ?? 0,
                profileId: profileId,
                title: title,
                points: points,
                notes: (obj["notes"] as? String) ?? "",
                timestamp: int64Value(obj["timestamp"]) ?? nowMs
            )
        }

        let rawPresets = raw["presets"] as? [[String: Any]] ?? []
        let presets: [BehaviorPreset] = try rawPresets.map { obj in
            guard let title = obj["title"] as? String,
                  let defaultPoints = intValue(obj["defaultPoints"]) else {
                throw DataExporterError.invalidJsonFormat
            }
            return BehaviorPreset(
                id: int64Value(obj["id"]) ?? 0,
                title: title,
                defaultPoints: defaultPoints,
                emoji: (obj["emoji"] as? String) ?? "⭐"
            )
        }

        return KudozBackupData(profiles: profiles, entries: entries, presets: presets)
    }

    public static func writeTemporaryExportFile(fileName: String, content: String) throws -> URL {
        let dir = FileManager.default.temporaryDirectory.appendingPathComponent("kudoz_exports", isDirectory: true)
        try FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        let fileURL = dir.appendingPathComponent(fileName)
        try content.write(to: fileURL, atomically: true, encoding: .utf8)
        return fileURL
    }

    private static func csvEscape(_ value: String) -> String {
        let needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")
        if needsQuotes {
            return "\"\(value.replacingOccurrences(of: "\"", with: "\"\""))\""
        }
        return value
    }

    private static func int64Value(_ value: Any?) -> Int64? {
        if let num = value as? NSNumber { return num.int64Value }
        return nil
    }

    private static func intValue(_ value: Any?) -> Int? {
        if let num = value as? NSNumber { return num.intValue }
        return nil
    }
}
