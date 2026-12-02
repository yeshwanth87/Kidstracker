import XCTest
@testable import Kudoz

final class KudozTests: XCTestCase {

    // MARK: - DataExporter Tests

    func testBuildsEscapedCsvWithNotes() {
        let profiles = [KidProfile(id: 1, name: "Maya", avatarEmoji: "🦄")]
        let entries = [
            BehaviorEntry(
                id: 10,
                profileId: 1,
                title: "Kind Words, Sharing",
                points: 15,
                notes: "Shared \"Lego\" set\nwith brother",
                timestamp: 1_763_400_000_000
            ),
            BehaviorEntry(
                id: 11,
                profileId: 1,
                title: "Screen Time",
                points: -10,
                notes: "Extra 20 mins",
                timestamp: 1_763_403_600_000
            )
        ]

        let csv = DataExporter.buildCsv(profiles: profiles, entries: entries)
        XCTAssertTrue(csv.hasPrefix("Date,Time,Child Name,Type,Behavior,Stars/Zaps,Notes"))
        XCTAssertTrue(csv.contains("\"Kind Words, Sharing\""))
        XCTAssertTrue(csv.contains("\"Shared \"\"Lego\"\" set\nwith brother\""))
        XCTAssertTrue(csv.contains("Zap (-)"))
        XCTAssertTrue(csv.contains("-10"))
    }

    func testRoundTripsBackupJsonCleanly() throws {
        let profiles = [
            KidProfile(id: 1, name: "Leo", avatarEmoji: "🚀", monthlyGoal: 120, rewardTitle: "Park Trip")
        ]
        let entries = [
            BehaviorEntry(id: 5, profileId: 1, title: "Cleaned Room", points: 20, notes: "Spotless!")
        ]
        let presets = [
            BehaviorPreset(id: 2, title: "Reading", defaultPoints: 10, emoji: "📖")
        ]

        let json = try DataExporter.buildBackupJson(profiles: profiles, entries: entries, presets: presets)
        let parsed = try DataExporter.parseBackupJson(json)

        XCTAssertEqual(parsed.profiles.count, 1)
        XCTAssertEqual(parsed.profiles.first?.name, "Leo")
        XCTAssertEqual(parsed.profiles.first?.rewardTitle, "Park Trip")
        XCTAssertEqual(parsed.entries.count, 1)
        XCTAssertEqual(parsed.entries.first?.notes, "Spotless!")
        XCTAssertEqual(parsed.presets.count, 1)
        XCTAssertEqual(parsed.presets.first?.title, "Reading")
    }

    // MARK: - MonthlySummary Tests

    func testCalculatesCumulativeScoreAndBreakdownCorrectly() {
        let testProfile = KidProfile(
            id: 1,
            name: "Maya",
            avatarEmoji: "🦄",
            monthlyGoal: 100,
            rewardTitle: "Zoo Trip"
        )
        let entries = [
            BehaviorEntry(id: 1, profileId: 1, title: "Finished Homework", points: 15, notes: "All math done!"),
            BehaviorEntry(id: 2, profileId: 1, title: "Finished Homework", points: 15, notes: "Super fast"),
            BehaviorEntry(id: 3, profileId: 1, title: "Cleaned Room", points: 20, notes: ""),
            BehaviorEntry(id: 4, profileId: 1, title: "Too Much Screen Time", points: -10, notes: "Extra 30 mins"),
            BehaviorEntry(id: 5, profileId: 1, title: "Tantrum", points: -15, notes: "Before dinner")
        ]

        let summary = MonthlySummary(
            yearMonth: YearMonthValue(year: 2026, month: 11),
            profile: testProfile,
            entries: entries
        )

        XCTAssertEqual(summary.totalGoodPoints, 50)
        XCTAssertEqual(summary.totalUnwantedPoints, -25)
        XCTAssertEqual(summary.netScore, 25)
        XCTAssertEqual(summary.goodCount, 3)
        XCTAssertEqual(summary.unwantedCount, 2)
        XCTAssertFalse(summary.goalReached)
        XCTAssertEqual(summary.pointsRemainingToGoal, 75)
        XCTAssertEqual(summary.topGoodHabits.first?.title, "Finished Homework")
        XCTAssertEqual(summary.topGoodHabits.first?.totalPoints, 30)
        XCTAssertEqual(summary.topUnwantedHabits.first?.title, "Tantrum")
    }

    func testDetectsGoalReachedAndFormatsShareableReport() {
        let testProfile = KidProfile(
            id: 1,
            name: "Maya",
            avatarEmoji: "🦄",
            monthlyGoal: 100,
            rewardTitle: "Zoo Trip"
        )
        let entries = [
            BehaviorEntry(id: 1, profileId: 1, title: "Helped with Chores", points: 60, notes: "Cleaned backyard"),
            BehaviorEntry(id: 2, profileId: 1, title: "Kind Words", points: 50, notes: "Shared toys")
        ]

        let summary = MonthlySummary(
            yearMonth: YearMonthValue(year: 2026, month: 11),
            profile: testProfile,
            entries: entries
        )

        XCTAssertTrue(summary.goalReached)
        XCTAssertEqual(summary.pointsRemainingToGoal, 0)
        XCTAssertEqual(summary.rank.title, "Super Champion")

        let report = summary.formatShareableReport()
        XCTAssertTrue(report.contains("Monthly Mission Report"))
        XCTAssertTrue(report.contains("Maya"))
        XCTAssertTrue(report.contains("+110 ⭐"))
        XCTAssertTrue(report.contains("Zoo Trip"))
        XCTAssertTrue(report.contains("Cleaned backyard"))
    }

    // MARK: - PinHasher & Lockout Tests

    func testHashesAndVerifiesParentPinCorrectly() {
        let salt = PinHasher.generateSaltHex()
        let hash = PinHasher.hashPin("2468", saltHex: salt)

        XCTAssertTrue(PinHasher.verify(pin: "2468", saltHex: salt, expectedHash: hash))
        XCTAssertFalse(PinHasher.verify(pin: "1234", saltHex: salt, expectedHash: hash))
        XCTAssertFalse(PinHasher.verify(pin: "", saltHex: salt, expectedHash: hash))
    }

    func testGeneratesUniqueSaltsAndDistinctHashes() {
        let salt1 = PinHasher.generateSaltHex()
        let salt2 = PinHasher.generateSaltHex()

        XCTAssertNotEqual(salt1, salt2)
        XCTAssertNotEqual(
            PinHasher.hashPin("1357", saltHex: salt1),
            PinHasher.hashPin("1357", saltHex: salt2)
        )
    }

    @MainActor
    func testPinLockoutAfterFiveFailedAttempts() {
        let prefs = PinPreferences(secureStore: InMemorySecureStore())
        prefs.setPin("2468")
        XCTAssertTrue(prefs.isPinEnabled)

        for attempt in 1...4 {
            let res = prefs.verifyPin("0000")
            XCTAssertEqual(res, .invalid(attemptsRemaining: 5 - attempt))
        }

        let fifth = prefs.verifyPin("0000")
        if case .lockedOut(let seconds) = fifth {
            XCTAssertGreaterThan(seconds, 0)
        } else {
            XCTFail("Expected lockout on 5th failed attempt")
        }
    }

    // MARK: - Constellation Catalog Tests

    func testCatalogContainsAll88ConstellationsAcross12Months() {
        XCTAssertEqual(ConstellationCatalog.all88.count, 88)
        for month in 1...12 {
            XCTAssertFalse(ConstellationCatalog.constellations(forMonth: month).isEmpty)
        }
    }
}
