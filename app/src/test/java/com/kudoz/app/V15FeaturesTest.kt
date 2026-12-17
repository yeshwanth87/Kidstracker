package com.kudoz.app

import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.HabitTier
import com.kudoz.app.data.model.HabitTierSerializer
import com.kudoz.app.data.model.InsightsCalculator
import com.kudoz.app.data.model.RoutineSlot
import com.kudoz.app.data.model.StreakCalculator
import com.kudoz.app.ui.components.DemoVideoTimeline
import com.kudoz.app.ui.viewmodel.KudozUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

class V15FeaturesTest {

    @Test
    fun habitTierSerializerRoundTripsPositiveZeroAndNegative() {
        val input = listOf(
            HabitTier("By 7:30 AM", 10),
            HabitTier("By 7:45 AM", 5),
            HabitTier("8:00 AM+", 0),
            HabitTier("After 8:30 AM", -5)
        )
        val json = HabitTierSerializer.encode(input)
        val decoded = HabitTierSerializer.decode(json)

        assertEquals(4, decoded.size)
        assertEquals("By 7:30 AM", decoded[0].label)
        assertEquals(10, decoded[0].points)
        assertEquals(0, decoded[2].points)
        assertEquals(-5, decoded[3].points)
        assertTrue(HabitTierSerializer.decode("").isEmpty())
    }

    @Test
    fun routineSlotMapsHoursAndFallback() {
        assertEquals(RoutineSlot.MORNING, RoutineSlot.forHour(7))
        assertEquals(RoutineSlot.AFTERNOON, RoutineSlot.forHour(14))
        assertEquals(RoutineSlot.EVENING, RoutineSlot.forHour(20))
        assertEquals(RoutineSlot.ANYTIME, RoutineSlot.fromName("UNKNOWN_SLOT"))
    }

    @Test
    fun insightsFiltersEntriesByCalendarDateIncludingZeroPoints() {
        val zone = ZoneId.of("UTC")
        val dec10 = LocalDate.of(2026, 12, 10)
        val dec14 = LocalDate.of(2026, 12, 14)

        val entries = listOf(
            BehaviorEntry(
                id = 1L,
                profileId = 1L,
                title = "Wake Up Time",
                points = 0,
                notes = "8:00 AM+",
                timestamp = dec10.atTime(LocalTime.of(8, 15)).atZone(zone).toInstant().toEpochMilli()
            ),
            BehaviorEntry(
                id = 2L,
                profileId = 1L,
                title = "Morning Brush",
                points = 5,
                notes = "Done",
                timestamp = dec14.atTime(LocalTime.of(7, 30)).atZone(zone).toInstant().toEpochMilli()
            )
        )

        val dec10Entries = InsightsCalculator.computeEntriesForDate(entries, dec10, zone)
        assertEquals(1, dec10Entries.size)
        assertEquals(0, dec10Entries.first().points)

        val loggedByTitle = InsightsCalculator.computeLoggedEntriesByTitleForDate(entries, dec10, zone)
        assertTrue("wake up time" in loggedByTitle)
        assertEquals("8:00 AM+", loggedByTitle["wake up time"]?.notes)

        val monthDates = InsightsCalculator.computeDatesWithEntries(entries, YearMonth.of(2026, 12), zone)
        assertEquals(setOf(dec10, dec14), monthDates)
    }

    @Test
    fun streakCalculatorDoesNotCountZeroPointOnlyDayAsStarDay() {
        val zone = ZoneId.of("UTC")
        val today = LocalDate.of(2026, 12, 14)
        val entries = listOf(
            BehaviorEntry(
                id = 1L,
                profileId = 1L,
                title = "Wake Up Time",
                points = 0,
                notes = "8:00 AM+",
                timestamp = today.atTime(LocalTime.of(8, 0)).atZone(zone).toInstant().toEpochMilli()
            )
        )

        val streak = StreakCalculator.calculate(entries, referenceDate = today, zoneId = zone)
        assertEquals(0, streak.currentStreakDays)
        assertEquals(0, streak.totalStarDays)
    }

    @Test
    fun demoVideoTimelineMapsElapsedMsToAllFiveFeatureScenes() {
        assertEquals(5, DemoVideoTimeline.scenes.size)
        assertEquals(0, DemoVideoTimeline.sceneIndexForElapsed(0))
        assertEquals(1, DemoVideoTimeline.sceneIndexForElapsed(5_000))
        assertEquals(2, DemoVideoTimeline.sceneIndexForElapsed(11_200))
        assertEquals(4, DemoVideoTimeline.sceneIndexForElapsed(DemoVideoTimeline.totalDurationMs))
        assertEquals("0:07", DemoVideoTimeline.formatTimestamp(7_400))
        assertEquals("0:25", DemoVideoTimeline.formatTimestamp(DemoVideoTimeline.totalDurationMs))
    }

    @Test
    fun dailyRoutinesIncludeBothStarAndZapRoutinePresets() {
        val state = KudozUiState(
            presets = listOf(
                BehaviorPreset(
                    id = 1L,
                    title = "Morning Brush",
                    defaultPoints = 5,
                    emoji = "🪥",
                    isDailyQuest = true,
                    routineSlot = RoutineSlot.MORNING.name
                ),
                BehaviorPreset(
                    id = 2L,
                    title = "Excess Screen Time",
                    defaultPoints = -10,
                    emoji = "⚡",
                    isDailyQuest = true,
                    routineSlot = RoutineSlot.EVENING.name
                ),
                BehaviorPreset(
                    id = 3L,
                    title = "One-Time Zap",
                    defaultPoints = -5,
                    emoji = "⚡",
                    isDailyQuest = false
                )
            )
        )

        assertEquals(2, state.dailyQuests.size)
        assertEquals(listOf("Morning Brush", "Excess Screen Time"), state.dailyQuests.map { it.title })
    }
}
