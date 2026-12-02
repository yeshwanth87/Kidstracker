import SwiftUI

public struct KidProfile: Identifiable, Codable, Equatable, Hashable, Sendable {
    public var id: Int64
    public var name: String
    public var avatarEmoji: String
    public var accentColorHex: Int64
    public var monthlyGoal: Int
    public var rewardTitle: String
    public var createdAt: Int64

    public init(
        id: Int64 = 0,
        name: String,
        avatarEmoji: String = "🦁",
        accentColorHex: Int64 = 0xFF4F46E5,
        monthlyGoal: Int = 100,
        rewardTitle: String = "",
        createdAt: Int64 = Int64(Date().timeIntervalSince1970 * 1000)
    ) {
        self.id = id
        self.name = name
        self.avatarEmoji = avatarEmoji
        self.accentColorHex = accentColorHex
        self.monthlyGoal = monthlyGoal
        self.rewardTitle = rewardTitle
        self.createdAt = createdAt
    }
}

public enum ProfileDefaults {
    public static let avatars: [String] = [
        "🦁", "🦄", "🚀", "🦖", "🦋", "🐼",
        "🦊", "🌟", "🐱", "🐶", "🎨", "⚽",
        "🐰", "🐙", "🤖", "🌈"
    ]

    public static let accentColors: [Int64] = [
        0xFF4F46E5, // Indigo
        0xFF0EA5E9, // Sky Blue
        0xFF10B981, // Emerald
        0xFFF59E0B, // Amber
        0xFFEC4899, // Pink
        0xFF8B5CF6, // Violet
        0xFFEF4444, // Coral Red
        0xFF14B8A6  // Teal
    ]
}
