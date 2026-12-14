package com.kudoz.app

import com.kudoz.app.data.export.DataExporter
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.HabitTier
import com.kudoz.app.data.model.HabitTierSerializer
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.RoutineSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataExporterTest {

    @Test
    fun buildsEscapedCsvWithNotes() {
        val profiles = listOf(KidProfile(id = 1L, name = "Maya", avatarEmoji = "🦄"))
        val entries = listOf(
            BehaviorEntry(
                id = 10L,
                profileId = 1L,
                title = "Kind Words, Sharing",
                points = 15,
                notes = "Shared \"Lego\" set\nwith brother",
                timestamp = 1763400000000L
            ),
            BehaviorEntry(
                id = 11L,
                profileId = 1L,
                title = "Screen Time",
                points = -10,
                notes = "Extra 20 mins",
                timestamp = 1763403600000L
            )
        )

        val csv = DataExporter.buildCsv(profiles, entries)
        assertTrue(csv.startsWith("Date,Time,Child Name,Type,Behavior,Stars/Zaps,Notes"))
        assertTrue(csv.contains("\"Kind Words, Sharing\""))
        assertTrue(csv.contains("\"Shared \"\"Lego\"\" set\nwith brother\""))
        assertTrue(csv.contains("Zap (-)"))
        assertTrue(csv.contains("-10"))
    }

    @Test
    fun roundTripsBackupJsonCleanly() {
        val profiles = listOf(
            KidProfile(
                id = 1L,
                name = "Leo",
                avatarEmoji = "🚀",
                monthlyGoal = 120,
                rewardTitle = "Park Trip",
                ageGroup = AgeGroup.AGES_5_7.name,
                milestoneTheme = ExplorerRealm.DINOSAURS.name
            )
        )
        val entries = listOf(
            BehaviorEntry(id = 5L, profileId = 1L, title = "Cleaned Room", points = 20, notes = "Spotless!"),
            BehaviorEntry(id = 6L, profileId = 1L, title = "Wake Up Time", points = 0, notes = "8:00 AM+")
        )
        val encodedTiers = HabitTierSerializer.encode(
            listOf(HabitTier("By 7:30 AM", 10), HabitTier("8:00 AM+", 0))
        )
        val presets = listOf(
            BehaviorPreset(
                id = 2L,
                title = "Reading",
                defaultPoints = 10,
                emoji = "📖",
                isDailyQuest = true,
                routineSlot = RoutineSlot.EVENING.name,
                tiersJson = encodedTiers
            )
        )
        val redemptions = listOf(
            RewardRedemption(
                id = 3L,
                profileId = 1L,
                yearMonth = "2026-11",
                rewardTitle = "Park Trip",
                starsTarget = 120,
                starsAchieved = 135,
                pointsSpent = 30
            )
        )
        val overrides = listOf(
            MilestoneOverride(
                id = 9L,
                profileId = 1L,
                milestoneId = "dino_trex",
                customName = "Rexy Buddy",
                customEmoji = "🦖",
                customRequiredStars = 15,
                customFact = "Loved the museum tour!",
                customLesson = "Stay curious."
            )
        )
        val rewardItems = listOf(
            RewardItem(
                id = 12L,
                profileId = 1L,
                title = "Ice Cream Cone",
                emoji = "🍦",
                starCost = 25
            )
        )

        val json = DataExporter.buildBackupJson(profiles, entries, presets, redemptions, overrides, rewardItems)
        val parsed = DataExporter.parseBackupJson(json)

        assertEquals(1, parsed.profiles.size)
        assertEquals("Leo", parsed.profiles.first().name)
        assertEquals("Park Trip", parsed.profiles.first().rewardTitle)
        assertEquals(AgeGroup.AGES_5_7.name, parsed.profiles.first().ageGroup)
        assertEquals(ExplorerRealm.DINOSAURS.name, parsed.profiles.first().milestoneTheme)
        assertEquals(2, parsed.entries.size)
        assertEquals("Spotless!", parsed.entries.first().notes)
        assertEquals(0, parsed.entries[1].points)
        assertEquals(1, parsed.presets.size)
        assertEquals("Reading", parsed.presets.first().title)
        assertTrue(parsed.presets.first().isDailyQuest)
        assertEquals(RoutineSlot.EVENING.name, parsed.presets.first().routineSlot)
        assertEquals(2, parsed.presets.first().tiers.size)
        assertEquals(1, parsed.redemptions.size)
        assertEquals("2026-11", parsed.redemptions.first().yearMonth)
        assertEquals(135, parsed.redemptions.first().starsAchieved)
        assertEquals(30, parsed.redemptions.first().pointsSpent)
        assertEquals(1, parsed.milestoneOverrides.size)
        assertEquals("Rexy Buddy", parsed.milestoneOverrides.first().customName)
        assertEquals(15, parsed.milestoneOverrides.first().customRequiredStars)
        assertEquals(1, parsed.rewardItems.size)
        assertEquals("Ice Cream Cone", parsed.rewardItems.first().title)
        assertEquals(25, parsed.rewardItems.first().starCost)
    }

    @Test
    fun parsesLegacyBackupWithoutV3FieldsSafely() {
        val legacyJson = """
            {
              "schemaVersion": 2,
              "profiles": [
                {
                  "id": 4,
                  "name": "Maya",
                  "avatarEmoji": "🦄",
                  "accentColorHex": 4283385573,
                  "monthlyGoal": 100,
                  "rewardTitle": "Ice Cream",
                  "createdAt": 1700000000000
                }
              ],
              "entries": [],
              "presets": [
                {
                  "id": 1,
                  "title": "Helped",
                  "defaultPoints": 10,
                  "emoji": "🤝",
                  "isDailyQuest": false
                }
              ]
            }
        """.trimIndent()

        val parsed = DataExporter.parseBackupJson(legacyJson)
        assertEquals(1, parsed.profiles.size)
        assertEquals(AgeGroup.AGES_8_10.name, parsed.profiles.first().ageGroup)
        assertEquals(ExplorerRealm.CONSTELLATIONS.name, parsed.profiles.first().milestoneTheme)
        assertTrue(parsed.milestoneOverrides.isEmpty())
        assertEquals(1, parsed.presets.size)
        assertEquals(RoutineSlot.ANYTIME.name, parsed.presets.first().routineSlot)
        assertTrue(parsed.presets.first().tiers.isEmpty())
    }
}
