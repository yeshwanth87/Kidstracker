import Foundation

public struct YearMonthValue: Equatable, Hashable, Comparable, Codable, Sendable {
    public let year: Int
    public let month: Int // 1...12

    public init(year: Int, month: Int) {
        self.year = year
        self.month = min(max(month, 1), 12)
    }

    public static func now(calendar: Calendar = .current) -> YearMonthValue {
        let comps = calendar.dateComponents([.year, .month], from: Date())
        return YearMonthValue(year: comps.year ?? 2026, month: comps.month ?? 1)
    }

    public func minusMonths(_ count: Int) -> YearMonthValue {
        let totalMonths = year * 12 + (month - 1) - count
        let newYear = totalMonths >= 0 ? totalMonths / 12 : (totalMonths - 11) / 12
        let newMonth = ((totalMonths % 12) + 12) % 12 + 1
        return YearMonthValue(year: newYear, month: newMonth)
    }

    public func plusMonths(_ count: Int) -> YearMonthValue {
        minusMonths(-count)
    }

    public static func < (lhs: YearMonthValue, rhs: YearMonthValue) -> Bool {
        if lhs.year != rhs.year { return lhs.year < rhs.year }
        return lhs.month < rhs.month
    }

    public func epochRangeMillis(calendar: Calendar = .current) -> (start: Int64, end: Int64) {
        var startComps = DateComponents()
        startComps.year = year
        startComps.month = month
        startComps.day = 1
        startComps.hour = 0
        startComps.minute = 0
        startComps.second = 0

        let startDate = calendar.date(from: startComps) ?? Date()
        let nextDate = calendar.date(byAdding: .month, value: 1, to: startDate) ?? startDate
        return (
            Int64(startDate.timeIntervalSince1970 * 1000),
            Int64(nextDate.timeIntervalSince1970 * 1000)
        )
    }

    public func formattedMonthYear(locale: Locale = .current, calendar: Calendar = .current) -> String {
        var comps = DateComponents()
        comps.year = year
        comps.month = month
        comps.day = 1
        let date = calendar.date(from: comps) ?? Date()
        let formatter = DateTimeFormatterHelper.monthYear(locale: locale)
        return formatter.string(from: date)
    }

    public func formattedMonthName(locale: Locale = .current, calendar: Calendar = .current) -> String {
        var comps = DateComponents()
        comps.year = year
        comps.month = month
        comps.day = 1
        let date = calendar.date(from: comps) ?? Date()
        let formatter = DateTimeFormatterHelper.monthOnly(locale: locale)
        return formatter.string(from: date)
    }
}

private enum DateTimeFormatterHelper {
    static func monthYear(locale: Locale) -> DateFormatter {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "MMMM yyyy"
        return f
    }

    static func monthOnly(locale: Locale) -> DateFormatter {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "MMMM"
        return f
    }
}

public struct HabitStat: Identifiable, Equatable {
    public var id: String { title }
    public let title: String
    public let count: Int
    public let totalPoints: Int

    public init(title: String, count: Int, totalPoints: Int) {
        self.title = title
        self.count = count
        self.totalPoints = totalPoints
    }
}

public struct MonthlyRank: Equatable {
    public let title: String
    public let emoji: String
    public let message: String

    public init(title: String, emoji: String, message: String) {
        self.title = title
        self.emoji = emoji
        self.message = message
    }
}

public struct MonthlySummary: Equatable {
    public let yearMonth: YearMonthValue
    public let profile: KidProfile
    public let entries: [BehaviorEntry]

    public let totalGoodPoints: Int
    public let totalUnwantedPoints: Int
    public let netScore: Int
    public let goodCount: Int
    public let unwantedCount: Int
    public let totalCount: Int
    public let topGoodHabits: [HabitStat]
    public let topUnwantedHabits: [HabitStat]

    public init(yearMonth: YearMonthValue, profile: KidProfile, entries: [BehaviorEntry]) {
        self.yearMonth = yearMonth
        self.profile = profile
        self.entries = entries

        let goodEntries = entries.filter { $0.points > 0 }
        let unwantedEntries = entries.filter { $0.points < 0 }

        self.totalGoodPoints = goodEntries.reduce(0) { $0 + $1.points }
        self.totalUnwantedPoints = unwantedEntries.reduce(0) { $0 + $1.points }
        self.netScore = self.totalGoodPoints + self.totalUnwantedPoints
        self.goodCount = goodEntries.count
        self.unwantedCount = unwantedEntries.count
        self.totalCount = entries.count

        let goodGrouped = Dictionary(grouping: goodEntries) {
            $0.title.trimmingCharacters(in: .whitespacesAndNewlines)
        }
        self.topGoodHabits = goodGrouped.map { title, list in
            HabitStat(title: title, count: list.count, totalPoints: list.reduce(0) { $0 + $1.points })
        }
        .sorted { $0.totalPoints > $1.totalPoints }
        .prefix(5)
        .map { $0 }

        let unwantedGrouped = Dictionary(grouping: unwantedEntries) {
            $0.title.trimmingCharacters(in: .whitespacesAndNewlines)
        }
        self.topUnwantedHabits = unwantedGrouped.map { title, list in
            HabitStat(title: title, count: list.count, totalPoints: list.reduce(0) { $0 + $1.points })
        }
        .sorted { $0.totalPoints < $1.totalPoints }
        .prefix(5)
        .map { $0 }
    }

    public var positivityRatio: Float {
        let totalAbs = totalGoodPoints + abs(totalUnwantedPoints)
        return totalAbs == 0 ? 1.0 : Float(totalGoodPoints) / Float(totalAbs)
    }

    public var goalProgress: Float {
        if profile.monthlyGoal <= 0 { return 1.0 }
        let raw = Float(netScore) / Float(profile.monthlyGoal)
        return min(max(raw, 0.0), 1.0)
    }

    public var goalReached: Bool {
        netScore >= profile.monthlyGoal
    }

    public var pointsRemainingToGoal: Int {
        max(profile.monthlyGoal - netScore, 0)
    }

    public var rank: MonthlyRank {
        let ratio = profile.monthlyGoal > 0 ? Float(netScore) / Float(profile.monthlyGoal) : 0.0
        if entries.isEmpty {
            return MonthlyRank(title: "Fresh Start", emoji: "🌱", message: "Ready to earn your first Stars!")
        } else if ratio >= 1.25 {
            return MonthlyRank(title: "Kudoz Legend", emoji: "👑", message: "Legendary mission! Above and beyond!")
        } else if ratio >= 1.0 {
            return MonthlyRank(title: "Super Champion", emoji: "🏆", message: "Monthly Mission complete! Time to celebrate!")
        } else if ratio >= 0.7 {
            return MonthlyRank(title: "Habit Hero", emoji: "🦸", message: "Awesome Stars — almost at the Mission Goal!")
        } else if ratio >= 0.4 {
            return MonthlyRank(title: "Rising Star", emoji: "⭐", message: "Great momentum, keep dodging those Zaps!")
        } else if netScore >= 0 {
            return MonthlyRank(title: "Brave Explorer", emoji: "🚀", message: "Every Star builds awesome daily habits!")
        } else {
            return MonthlyRank(title: "Shields Up", emoji: "🛡️", message: "A few Zaps this month — tomorrow is a fresh mission!")
        }
    }

    // MARK: - 88 Constellations Cosmic Milestones
    public var monthlyConstellations: [Constellation] {
        ConstellationCatalog.constellations(forMonth: yearMonth.month)
    }

    public var unlockedConstellations: [Constellation] {
        ConstellationCatalog.unlockedConstellations(forMonth: yearMonth.month, netStars: netScore)
    }

    public var highestUnlockedConstellation: Constellation? {
        ConstellationCatalog.highestUnlocked(forMonth: yearMonth.month, netStars: netScore)
    }

    public var nextConstellation: Constellation? {
        ConstellationCatalog.nextMilestone(forMonth: yearMonth.month, netStars: netScore)
    }

    public var starsToNextConstellation: Int {
        guard let next = nextConstellation else { return 0 }
        return max(next.requiredStars - netScore, 0)
    }

    public func formatShareableReport() -> String {
        let monthLabel = yearMonth.formattedMonthYear()
        var lines: [String] = []
        lines.append("🚀 Kudoz Monthly Mission Report — \(monthLabel) 🚀")
        lines.append("Hero: \(profile.avatarEmoji) \(profile.name)")
        lines.append("Mission Badge: \(rank.emoji) \(rank.title)")
        lines.append("")
        lines.append("📊 Cumulative Mission Score")
        let netText = netScore >= 0 ? "+\(netScore)" : "\(netScore)"
        lines.append("• Net Score: \(netText) ⭐ (Mission Goal: \(profile.monthlyGoal) ⭐)")
        lines.append("• Stars Earned: +\(totalGoodPoints) ⭐ (\(goodCount) entries)")
        lines.append("• Zaps Taken: \(totalUnwantedPoints) ⚡ (\(unwantedCount) entries)")
        if !profile.rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            let status = goalReached ? "✅ Unlocked!" : "⏳ \(pointsRemainingToGoal) ⭐ to go"
            lines.append("• Mission Reward: \(profile.rewardTitle) (\(status))")
        }
        if !topGoodHabits.isEmpty {
            lines.append("")
            lines.append("⭐ Top Star Habits:")
            for stat in topGoodHabits {
                lines.append("  - \(stat.title): +\(stat.totalPoints) ⭐ (\(stat.count)x)")
            }
        }
        if !topUnwantedHabits.isEmpty {
            lines.append("")
            lines.append("⚡ Zaps to Dodge Next Month:")
            for stat in topUnwantedHabits {
                lines.append("  - \(stat.title): \(stat.totalPoints) ⚡ (\(stat.count)x)")
            }
        }
        let notedEntries = entries.filter { !$0.notes.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }
        if !notedEntries.isEmpty {
            lines.append("")
            lines.append("📝 Mission Log Notes:")
            for entry in notedEntries.prefix(10) {
                let pts = entry.points >= 0 ? "+\(entry.points) ⭐" : "\(entry.points) ⚡"
                lines.append("  - \(entry.title) (\(pts)): \(entry.notes)")
            }
        }
        return lines.joined(separator: "\n")
    }
}
