import Foundation

public struct BehaviorPreset: Identifiable, Codable, Equatable, Hashable, Sendable {
    public var id: Int64
    public var title: String
    public var defaultPoints: Int // Positive = good, Negative = unwanted
    public var emoji: String

    public var isPositive: Bool {
        defaultPoints >= 0
    }

    public init(
        id: Int64 = 0,
        title: String,
        defaultPoints: Int,
        emoji: String
    ) {
        self.id = id
        self.title = title
        self.defaultPoints = defaultPoints
        self.emoji = emoji
    }
}

public enum DefaultPresets {
    public static let initialList: [BehaviorPreset] = [
        // Good behaviors (+)
        BehaviorPreset(title: "Finished Homework", defaultPoints: 15, emoji: "📚"),
        BehaviorPreset(title: "Cleaned Room", defaultPoints: 15, emoji: "🧹"),
        BehaviorPreset(title: "Brushed Teeth", defaultPoints: 5, emoji: "🪥"),
        BehaviorPreset(title: "Kind Words & Sharing", defaultPoints: 10, emoji: "💛"),
        BehaviorPreset(title: "Helped with Chores", defaultPoints: 10, emoji: "🤝"),
        BehaviorPreset(title: "Ate Healthy Meal", defaultPoints: 10, emoji: "🥦"),
        BehaviorPreset(title: "Bedtime on Time", defaultPoints: 10, emoji: "🌙"),
        BehaviorPreset(title: "Reading Time", defaultPoints: 10, emoji: "📖"),

        // Unwanted behaviors (-)
        BehaviorPreset(title: "Too Much Screen Time", defaultPoints: -10, emoji: "📱"),
        BehaviorPreset(title: "Tantrum or Yelling", defaultPoints: -15, emoji: "⚡"),
        BehaviorPreset(title: "Refused Chores", defaultPoints: -10, emoji: "🙅"),
        BehaviorPreset(title: "Unkind Words / Fighting", defaultPoints: -15, emoji: "🌩️"),
        BehaviorPreset(title: "Left Mess Behind", defaultPoints: -5, emoji: "🧸"),
        BehaviorPreset(title: "Stayed Up Past Bedtime", defaultPoints: -10, emoji: "🦉")
    ]
}
