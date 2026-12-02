import Foundation

public struct BehaviorEntry: Identifiable, Codable, Equatable, Hashable, Sendable {
    public var id: Int64
    public var profileId: Int64
    public var title: String
    public var points: Int // Positive for good behavior, negative for unwanted behavior
    public var notes: String
    public var timestamp: Int64 // Epoch milliseconds

    public var isPositive: Bool {
        points >= 0
    }

    public init(
        id: Int64 = 0,
        profileId: Int64,
        title: String,
        points: Int,
        notes: String = "",
        timestamp: Int64 = Int64(Date().timeIntervalSince1970 * 1000)
    ) {
        self.id = id
        self.profileId = profileId
        self.title = title
        self.points = points
        self.notes = notes
        self.timestamp = timestamp
    }
}
