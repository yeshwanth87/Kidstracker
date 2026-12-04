package com.kudoz.app.data.model

enum class AgeGroup(
    val label: String,
    val shortLabel: String,
    val badgeName: String,
    val starTargets: List<Int>
) {
    AGES_5_7(
        label = "Ages 5–7",
        shortLabel = "5–7 yrs",
        badgeName = "Little Explorers",
        starTargets = listOf(3, 7, 12, 18, 25, 34, 45, 58)
    ),
    AGES_8_10(
        label = "Ages 8–10",
        shortLabel = "8–10 yrs",
        badgeName = "Rising Adventurers",
        starTargets = listOf(5, 12, 20, 32, 48, 68, 90, 115)
    ),
    AGES_11_13(
        label = "Ages 11–13",
        shortLabel = "11–13 yrs",
        badgeName = "Junior Trailblazers",
        starTargets = listOf(8, 18, 30, 46, 65, 88, 115, 145)
    ),
    AGES_14_16(
        label = "Ages 14–16",
        shortLabel = "14–16 yrs",
        badgeName = "Master Navigators",
        starTargets = listOf(10, 24, 42, 62, 85, 112, 142, 175)
    );

    fun thresholdForSlot(slotIndex: Int): Int {
        val safeIdx = slotIndex.coerceIn(0, starTargets.lastIndex)
        return starTargets[safeIdx]
    }

    val isTeenTrack: Boolean
        get() = this == AGES_11_13 || this == AGES_14_16

    companion object {
        fun fromName(raw: String?): AgeGroup {
            return entries.find { it.name == raw } ?: AGES_8_10
        }
    }
}

enum class ExplorerRealm(
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val atlasTitle: String,
    val factHeader: String,
    val lessonHeader: String,
    val detailLabel: String,
    val monthlyExpeditions: List<String>
) {
    CONSTELLATIONS(
        title = "Space & Constellations",
        shortTitle = "Space",
        emoji = "🌌",
        atlasTitle = "88 Stargazer Atlas",
        factHeader = "Space Briefing",
        lessonHeader = "Cosmic Life Lesson",
        detailLabel = "Alpha Star",
        monthlyExpeditions = listOf(
            "Deep Winter Skies", "Bright Winter Hexagon", "Spring Lions & Bears",
            "Galactic Voyagers", "Northern Crown", "Summer Triangle Dawn",
            "Scorpius & Milky Way", "High Summer Zenith", "Autumn Heroes",
            "Winged Horse Skies", "Southern Waters", "Year-End Celestial Finale"
        )
    ),
    ANIMAL_KINGDOM(
        title = "Animal Kingdom",
        shortTitle = "Animals",
        emoji = "🦁",
        atlasTitle = "88 Animal Kingdom Atlas",
        factHeader = "Wildlife Fact",
        lessonHeader = "Nature Lesson",
        detailLabel = "Habitat",
        monthlyExpeditions = listOf(
            "Arctic & Polar Wildlife", "African Savanna Giants", "Tropical Rainforest",
            "Coastal Shores & Swimmers", "Meadows & Gardens", "Alpine & Forest Peaks",
            "Rivers & Wetlands", "Desert & Canyon Survivors", "Australian Outback",
            "Night Owls & Sky Flyers", "Lakes, Swamps & Streams", "Winter Legends"
        )
    ),
    DINOSAURS(
        title = "Dinosaurs & Prehistoric",
        shortTitle = "Dinosaurs",
        emoji = "🦕",
        atlasTitle = "88 Dino & Fossil Atlas",
        factHeader = "Fossil Discovery",
        lessonHeader = "Explorer Lesson",
        detailLabel = "Prehistoric Era",
        monthlyExpeditions = listOf(
            "Early Triassic Dawn", "Jurassic Forest Giants", "Armored Defenders",
            "Sky & Winged Reptiles", "Ancient Sea Monsters", "Cretaceous Predators",
            "Herd Builders & Horns", "Swift Feather Runners", "Duck-Billed Choir",
            "Gondwana Titans", "Ice Age Megafauna", "Museum Hall of Legends"
        )
    ),
    OCEAN_EXPLORERS(
        title = "Ocean & Deep Sea",
        shortTitle = "Ocean",
        emoji = "🌊",
        atlasTitle = "88 Ocean Explorer Atlas",
        factHeader = "Marine Briefing",
        lessonHeader = "Ocean Wisdom",
        detailLabel = "Ocean Zone",
        monthlyExpeditions = listOf(
            "Polar Ice Waters", "Sunlight Reef Gardens", "Dolphin & Whale Trails",
            "Kelp Forest Secrets", "Open Blue Pelagic", "Tidepool Critters",
            "Lagoon & Rays", "Twilight Zone Glow", "Deep Sea Trenches",
            "Migrating Voyagers", "Island Lagoons", "Great Ocean Champions"
        )
    ),
    ROCKETS_STEM(
        title = "Rockets & STEM",
        shortTitle = "Rockets",
        emoji = "🚀",
        atlasTitle = "88 Rockets & STEM Atlas",
        factHeader = "Engineering Brief",
        lessonHeader = "Builder Mindset",
        detailLabel = "Domain",
        monthlyExpeditions = listOf(
            "Moonshot Rockets", "Mars & Planetary Rovers", "Space Telescopes",
            "High-Speed Rails & Flight", "Deep-Sea & Polar Tech", "Clean Energy Pioneers",
            "Robotics & AI Helpers", "Mega Bridges & Tunnels", "Space Stations & Shuttles",
            "Everyday Smart Inventions", "Medical & Bio Breakthroughs", "Future Voyagers"
        )
    ),
    WORLD_WONDERS(
        title = "World Wonders & Pioneers",
        shortTitle = "Wonders",
        emoji = "🏛️",
        atlasTitle = "88 World Wonders Atlas",
        factHeader = "World Discovery",
        lessonHeader = "Character Lesson",
        detailLabel = "Region / Legacy",
        monthlyExpeditions = listOf(
            "Ancient Marvels", "Natural Earth Giants", "Science Trailblazers",
            "Great Explorers", "Mountain & Sky Wonders", "Waterfalls & Canyons",
            "Creative Minds & Arts", "Engineering Landmarks", "Ocean & Polar Pioneers",
            "Living Ecosystems", "Peace & Kindness Leaders", "Global Treasures"
        )
    );

    fun monthExpeditionTitle(month: Int): String {
        val idx = (month - 1).coerceIn(0, monthlyExpeditions.lastIndex)
        return monthlyExpeditions[idx]
    }

    companion object {
        fun fromName(raw: String?): ExplorerRealm {
            return entries.find { it.name == raw } ?: CONSTELLATIONS
        }
    }
}

data class RealmMilestoneSeed(
    val id: String,
    val name: String,
    val subtitle: String,
    val badgeDetail: String,
    val emoji: String,
    val month: Int,
    val kidFact: String,
    val deepFact: String,
    val kidLesson: String,
    val deepLesson: String
)

data class ExplorerMilestone(
    val id: String,
    val realm: ExplorerRealm,
    val name: String,
    val subtitle: String,
    val badgeDetail: String,
    val emoji: String,
    val month: Int,
    val slotIndex: Int,
    val requiredStars: Int,
    val fact: String,
    val lesson: String,
    val isCustomized: Boolean = false,
    val defaultName: String = name,
    val defaultEmoji: String = emoji,
    val defaultRequiredStars: Int = requiredStars,
    val defaultFact: String = fact,
    val defaultLesson: String = lesson
)

object ExplorerCatalog {

    fun getRawMilestones(
        realm: ExplorerRealm,
        ageGroup: AgeGroup
    ): List<ExplorerMilestone> {
        if (realm == ExplorerRealm.CONSTELLATIONS) {
            return ConstellationCatalog.all88
                .groupBy { it.month }
                .flatMap { (month, list) ->
                    list.mapIndexed { slotIdx, c ->
                        val target = ageGroup.thresholdForSlot(slotIdx)
                        val adaptedFact = when (ageGroup) {
                            AgeGroup.AGES_5_7 ->
                                "Look up in Month $month! ${c.name} shines with bright star ${c.alphaStar}. ${c.astronomyBriefing}"
                            AgeGroup.AGES_8_10 ->
                                c.astronomyBriefing
                            AgeGroup.AGES_11_13, AgeGroup.AGES_14_16 ->
                                "${c.astronomyBriefing} Key anchor star(s): ${c.alphaStar} (best observed around Month $month)."
                        }
                        ExplorerMilestone(
                            id = c.id,
                            realm = ExplorerRealm.CONSTELLATIONS,
                            name = c.name,
                            subtitle = c.englishTitle,
                            badgeDetail = c.alphaStar,
                            emoji = c.emoji,
                            month = month,
                            slotIndex = slotIdx,
                            requiredStars = target,
                            fact = adaptedFact,
                            lesson = c.lifeLesson
                        )
                    }
                }
        }

        val seeds = when (realm) {
            ExplorerRealm.ANIMAL_KINGDOM -> AnimalKingdomCatalog.all88
            ExplorerRealm.DINOSAURS -> DinosaursCatalog.all88
            ExplorerRealm.OCEAN_EXPLORERS -> OceanExplorersCatalog.all88
            ExplorerRealm.ROCKETS_STEM -> RocketsStemCatalog.all88
            ExplorerRealm.WORLD_WONDERS -> WorldWondersCatalog.all88
            ExplorerRealm.CONSTELLATIONS -> emptyList()
        }

        return seeds
            .groupBy { it.month }
            .flatMap { (month, list) ->
                list.mapIndexed { slotIdx, seed ->
                    val target = ageGroup.thresholdForSlot(slotIdx)
                    val fact = if (ageGroup.isTeenTrack) seed.deepFact else seed.kidFact
                    val lesson = if (ageGroup.isTeenTrack) seed.deepLesson else seed.kidLesson
                    ExplorerMilestone(
                        id = seed.id,
                        realm = realm,
                        name = seed.name,
                        subtitle = seed.subtitle,
                        badgeDetail = seed.badgeDetail,
                        emoji = seed.emoji,
                        month = month,
                        slotIndex = slotIdx,
                        requiredStars = target,
                        fact = fact,
                        lesson = lesson
                    )
                }
            }
    }

    fun getMilestonesForMonth(
        realm: ExplorerRealm,
        ageGroup: AgeGroup,
        month: Int,
        overrides: Map<String, MilestoneOverride> = emptyMap()
    ): List<ExplorerMilestone> {
        return getRawMilestones(realm, ageGroup)
            .filter { it.month == month }
            .map { base ->
                val custom = overrides[base.id]
                if (custom == null) {
                    base
                } else {
                    base.copy(
                        name = custom.customName.ifBlank { base.name },
                        emoji = custom.customEmoji.ifBlank { base.emoji },
                        requiredStars = custom.customRequiredStars.coerceAtLeast(1),
                        fact = custom.customFact.ifBlank { base.fact },
                        lesson = custom.customLesson.ifBlank { base.lesson },
                        isCustomized = true
                    )
                }
            }
            .sortedBy { it.requiredStars }
    }

    fun getHighestUnlocked(
        realm: ExplorerRealm,
        ageGroup: AgeGroup,
        month: Int,
        netScore: Int,
        overrides: Map<String, MilestoneOverride> = emptyMap()
    ): ExplorerMilestone? {
        return getMilestonesForMonth(realm, ageGroup, month, overrides)
            .lastOrNull { netScore >= it.requiredStars }
    }

    fun getNextMilestone(
        realm: ExplorerRealm,
        ageGroup: AgeGroup,
        month: Int,
        netScore: Int,
        overrides: Map<String, MilestoneOverride> = emptyMap()
    ): ExplorerMilestone? {
        return getMilestonesForMonth(realm, ageGroup, month, overrides)
            .firstOrNull { netScore < it.requiredStars }
    }

    fun getUnlockedForMonth(
        realm: ExplorerRealm,
        ageGroup: AgeGroup,
        month: Int,
        netScore: Int,
        overrides: Map<String, MilestoneOverride> = emptyMap()
    ): List<ExplorerMilestone> {
        return getMilestonesForMonth(realm, ageGroup, month, overrides)
            .filter { netScore >= it.requiredStars }
    }
}
