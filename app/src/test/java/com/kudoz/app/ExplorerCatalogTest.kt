package com.kudoz.app

import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.ExplorerCatalog
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.MonthlySummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class ExplorerCatalogTest {

    @Test
    fun allSixRealmsHave88UniqueMilestonesDistributedAcross12Months() {
        ExplorerRealm.entries.forEach { realm ->
            val all = ExplorerCatalog.getRawMilestones(realm, AgeGroup.AGES_8_10)
            assertEquals("Expected 88 milestones for ${realm.name}", 88, all.size)
            assertEquals("Expected unique IDs for ${realm.name}", 88, all.map { it.id }.toSet().size)

            for (month in 1..8) {
                val count = all.count { it.month == month }
                assertEquals("Month $month in ${realm.name} should have 7 milestones", 7, count)
            }
            for (month in 9..12) {
                val count = all.count { it.month == month }
                assertEquals("Month $month in ${realm.name} should have 8 milestones", 8, count)
            }

            all.forEach { m ->
                assertTrue("Name blank in ${realm.name}", m.name.isNotBlank())
                assertTrue("Emoji blank in ${realm.name}", m.emoji.isNotBlank())
                assertTrue("Fact blank in ${realm.name}", m.fact.isNotBlank())
                assertTrue("Lesson blank in ${realm.name}", m.lesson.isNotBlank())
                assertTrue("Stars must be positive in ${realm.name}", m.requiredStars > 0)
            }
        }
    }

    @Test
    fun ageGroupsScaleStarTargetsAndSwitchReadingDepth() {
        val month = 2
        val kidMilestones = ExplorerCatalog.getMilestonesForMonth(ExplorerRealm.ANIMAL_KINGDOM, AgeGroup.AGES_5_7, month)
        val midMilestones = ExplorerCatalog.getMilestonesForMonth(ExplorerRealm.ANIMAL_KINGDOM, AgeGroup.AGES_8_10, month)
        val tweenMilestones = ExplorerCatalog.getMilestonesForMonth(ExplorerRealm.ANIMAL_KINGDOM, AgeGroup.AGES_11_13, month)
        val teenMilestones = ExplorerCatalog.getMilestonesForMonth(ExplorerRealm.ANIMAL_KINGDOM, AgeGroup.AGES_14_16, month)

        assertEquals(7, kidMilestones.size)
        for (i in kidMilestones.indices) {
            assertTrue(kidMilestones[i].requiredStars <= midMilestones[i].requiredStars)
            assertTrue(midMilestones[i].requiredStars <= tweenMilestones[i].requiredStars)
            assertTrue(tweenMilestones[i].requiredStars <= teenMilestones[i].requiredStars)
        }

        // Teen track adapts science/character text depth
        assertNotEquals(kidMilestones.first().fact, teenMilestones.first().fact)
        assertNotEquals(kidMilestones.first().lesson, teenMilestones.first().lesson)
    }

    @Test
    fun milestoneOverrideCustomizesAndResetsCleanly() {
        val defaults = ExplorerCatalog.getMilestonesForMonth(
            realm = ExplorerRealm.DINOSAURS,
            ageGroup = AgeGroup.AGES_5_7,
            month = 1
        )
        val first = defaults.first()
        val customOverride = MilestoneOverride(
            id = 1L,
            profileId = 7L,
            milestoneId = first.id,
            customName = "Custom Dino Friend",
            customEmoji = "🐲",
            customRequiredStars = 2,
            customFact = "Our family visited the museum!",
            customLesson = "Curiosity keeps learning fun."
        )

        val customized = ExplorerCatalog.getMilestonesForMonth(
            realm = ExplorerRealm.DINOSAURS,
            ageGroup = AgeGroup.AGES_5_7,
            month = 1,
            overrides = mapOf(first.id to customOverride)
        )
        val updatedFirst = customized.first { it.id == first.id }
        assertTrue(updatedFirst.isCustomized)
        assertEquals("Custom Dino Friend", updatedFirst.name)
        assertEquals("🐲", updatedFirst.emoji)
        assertEquals(2, updatedFirst.requiredStars)
        assertEquals("Our family visited the museum!", updatedFirst.fact)
        assertEquals("Curiosity keeps learning fun.", updatedFirst.lesson)
        assertEquals(first.name, updatedFirst.defaultName)
        assertEquals(first.requiredStars, updatedFirst.defaultRequiredStars)

        // Resetting (no override present) restores default values
        val reset = ExplorerCatalog.getMilestonesForMonth(
            realm = ExplorerRealm.DINOSAURS,
            ageGroup = AgeGroup.AGES_5_7,
            month = 1,
            overrides = emptyMap()
        ).first { it.id == first.id }
        assertFalse(reset.isCustomized)
        assertEquals(first.name, reset.name)
        assertEquals(first.requiredStars, reset.requiredStars)
    }

    @Test
    fun monthlySummaryResolvesRealmAgeAndProgress() {
        val profile = KidProfile(
            id = 3L,
            name = "Aria",
            ageGroup = AgeGroup.AGES_5_7.name,
            milestoneTheme = ExplorerRealm.OCEAN_EXPLORERS.name
        )
        val summary = MonthlySummary(
            yearMonth = YearMonth.of(2026, 3),
            profile = profile,
            entries = listOf(
                BehaviorEntry(id = 1L, profileId = 3L, title = "Helped", points = 8)
            )
        )

        assertEquals(ExplorerRealm.OCEAN_EXPLORERS, summary.activeRealm)
        assertEquals(AgeGroup.AGES_5_7, summary.activeAgeGroup)
        assertEquals(7, summary.monthlyMilestones.size)
        // AGES_5_7 thresholds are [3, 7, 12, ...]; with 8 stars, slots 0 and 1 (3 and 7) unlock; next is 12 (4 to go)
        assertEquals(2, summary.unlockedMilestones.size)
        assertEquals(7, summary.highestUnlockedMilestone?.requiredStars)
        assertEquals(12, summary.nextMilestone?.requiredStars)
        assertEquals(4, summary.starsToNextMilestone)
    }
}
