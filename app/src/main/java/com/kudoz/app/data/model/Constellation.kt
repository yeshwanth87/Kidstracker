package com.kudoz.app.data.model

data class Constellation(
    val id: String,
    val name: String,
    val englishTitle: String,
    val alphaStar: String,
    val emoji: String,
    val month: Int, // 1 to 12 (Jan to Dec)
    val requiredStars: Int,
    val astronomyBriefing: String,
    val lifeLesson: String
)

object ConstellationCatalog {

    val all88: List<Constellation> = listOf(
        // ================= MONTH 1: JANUARY (7) — Deep Winter Skies =================
        Constellation(
            id = "orion",
            name = "Orion",
            englishTitle = "The Great Hunter",
            alphaStar = "Betelgeuse & Rigel",
            emoji = "🏹",
            month = 1,
            requiredStars = 5,
            astronomyBriefing = "Orion is one of the most recognizable constellations in the entire sky, famous for the three bright stars in his belt.",
            lifeLesson = "Orion stands tall through cold winter nights, reminding us to be brave and focus on our goals."
        ),
        Constellation(
            id = "canis_major",
            name = "Canis Major",
            englishTitle = "The Greater Dog",
            alphaStar = "Sirius",
            emoji = "🐕",
            month = 1,
            requiredStars = 12,
            astronomyBriefing = "Home to Sirius, the brightest star in Earth's entire night sky, glowing like a diamond across 8.6 light years.",
            lifeLesson = "A loyal companion star: true kindness and loyalty shine brighter than anything else."
        ),
        Constellation(
            id = "taurus",
            name = "Taurus",
            englishTitle = "The Sturdy Bull",
            alphaStar = "Aldebaran",
            emoji = "🐂",
            month = 1,
            requiredStars = 22,
            astronomyBriefing = "Taurus contains the famous Pleiades 'Seven Sisters' star cluster and the fiery orange giant Aldebaran.",
            lifeLesson = "Taurus represents patience and steady strength: taking your time gets the biggest jobs done."
        ),
        Constellation(
            id = "lepus",
            name = "Lepus",
            englishTitle = "The Hare",
            alphaStar = "Arneb",
            emoji = "🐇",
            month = 1,
            requiredStars = 35,
            astronomyBriefing = "Crouching just beneath Orion's feet, Lepus is a swift celestial rabbit racing across the cosmic meadow.",
            lifeLesson = "Quick thinking and gentle agility help you solve tough puzzles with a calm smile."
        ),
        Constellation(
            id = "monoceros",
            name = "Monoceros",
            englishTitle = "The Unicorn",
            alphaStar = "Beta Monocerotis",
            emoji = "🦄",
            month = 1,
            requiredStars = 50,
            astronomyBriefing = "A mystical constellation nestled in the winter Milky Way, home to the breathtaking Rosette Nebula.",
            lifeLesson = "Celebrate what makes you unique! Creative imagination turns ordinary days into adventures."
        ),
        Constellation(
            id = "canis_minor",
            name = "Canis Minor",
            englishTitle = "The Lesser Dog",
            alphaStar = "Procyon",
            emoji = "🐶",
            month = 1,
            requiredStars = 70,
            astronomyBriefing = "Though small, Canis Minor hosts Procyon, the 8th brightest star in the sky and an anchor of the Winter Triangle.",
            lifeLesson = "You don't need to be big to make a huge positive difference in your family and world."
        ),
        Constellation(
            id = "columba",
            name = "Columba",
            englishTitle = "The Dove of Peace",
            alphaStar = "Phact",
            emoji = "🕊️",
            month = 1,
            requiredStars = 95,
            astronomyBriefing = "Created by Dutch astronomer Petrus Plancius, Columba carries an olive branch across the southern starlight.",
            lifeLesson = "Bringing peace, sharing toys, and saying sorry when things go wrong makes you a true peacekeeper."
        ),

        // ================= MONTH 2: FEBRUARY (7) — Bright Winter Hexagon =================
        Constellation(
            id = "gemini",
            name = "Gemini",
            englishTitle = "The Celestial Twins",
            alphaStar = "Castor & Pollux",
            emoji = "👥",
            month = 2,
            requiredStars = 5,
            astronomyBriefing = "Castor and Pollux side by side anchor this constellation, representing legendary twin brothers who shared everything.",
            lifeLesson = "Teamwork and brotherhood: when we work together with friends and siblings, we shine twice as bright."
        ),
        Constellation(
            id = "auriga",
            name = "Auriga",
            englishTitle = "The Charioteer",
            alphaStar = "Capella",
            emoji = "🛞",
            month = 2,
            requiredStars = 12,
            astronomyBriefing = "Auriga features golden Capella, a fascinating system of four stars dancing in a cosmic waltz.",
            lifeLesson = "Stay in the driver's seat of your own choices: self-control keeps your chariot moving forward."
        ),
        Constellation(
            id = "carina",
            name = "Carina",
            englishTitle = "The Keel of the Argo",
            alphaStar = "Canopus",
            emoji = "⛵",
            month = 2,
            requiredStars = 22,
            astronomyBriefing = "Carina hosts Canopus, the second-brightest star in the sky, used by spacecraft to navigate deep space.",
            lifeLesson = "A sturdy keel keeps a ship balanced in rough waves. Honesty keeps your life steady."
        ),
        Constellation(
            id = "vela",
            name = "Vela",
            englishTitle = "The Sails",
            alphaStar = "Regor",
            emoji = "🌬️",
            month = 2,
            requiredStars = 35,
            astronomyBriefing = "Vela represents the billowing sails of the great mythical ship Argo Navis, catching stellar winds.",
            lifeLesson = "Catch the wind of curiosity! Keep learning new things and letting your sails fill with joy."
        ),
        Constellation(
            id = "puppis",
            name = "Puppis",
            englishTitle = "The Ship's Deck",
            alphaStar = "Naos",
            emoji = "🚢",
            month = 2,
            requiredStars = 50,
            astronomyBriefing = "Puppis contains dense open star clusters like glittering treasure chests spread across deep space.",
            lifeLesson = "Stand proud on your deck: taking responsibility for chores shows real leadership."
        ),
        Constellation(
            id = "pictor",
            name = "Pictor",
            englishTitle = "The Painter's Easel",
            alphaStar = "Alpha Pictoris",
            emoji = "🎨",
            month = 2,
            requiredStars = 70,
            astronomyBriefing = "Home to Beta Pictoris, one of the earliest stars discovered to have a disk where new planets are being born.",
            lifeLesson = "Every day is a blank canvas. Paint it with kind words, vibrant effort, and colorful smiles."
        ),
        Constellation(
            id = "caelum",
            name = "Caelum",
            englishTitle = "The Sculptor's Chisel",
            alphaStar = "Alpha Caeli",
            emoji = "🗿",
            month = 2,
            requiredStars = 95,
            astronomyBriefing = "A faint southern constellation representing the fine tool used by artists to carve marble into masterpieces.",
            lifeLesson = "Good daily habits chip away bad moods just like a chisel shapes a beautiful sculpture."
        ),

        // ================= MONTH 3: MARCH (7) — Early Spring Awakening =================
        Constellation(
            id = "leo",
            name = "Leo",
            englishTitle = "The Brave Lion",
            alphaStar = "Regulus",
            emoji = "🦁",
            month = 3,
            requiredStars = 5,
            astronomyBriefing = "Leo roars in the spring sky with bright star Regulus at his heart and a sickle of stars forming his proud mane.",
            lifeLesson = "Have courage to try hard tasks and speak up for those who need a friend."
        ),
        Constellation(
            id = "ursa_major",
            name = "Ursa Major",
            englishTitle = "The Great Bear",
            alphaStar = "Dubhe & Merak",
            emoji = "🐻",
            month = 3,
            requiredStars = 12,
            astronomyBriefing = "Contains the world-famous Big Dipper asterism, whose pointer stars guide stargazers straight to the North Star.",
            lifeLesson = "Be a guide for others! Helping a younger sibling or friend find their way is true greatness."
        ),
        Constellation(
            id = "cancer",
            name = "Cancer",
            englishTitle = "The Gentle Crab",
            alphaStar = "Tarf",
            emoji = "🦀",
            month = 3,
            requiredStars = 22,
            astronomyBriefing = "At the center of Cancer lies the Beehive Cluster (Messier 44), a swarm of over 1,000 glittering stars.",
            lifeLesson = "Hard on the outside, gentle inside: protecting your boundaries while keeping a warm heart."
        ),
        Constellation(
            id = "lynx",
            name = "Lynx",
            englishTitle = "The Keen-Eyed Cat",
            alphaStar = "Alpha Lyncis",
            emoji = "🐱",
            month = 3,
            requiredStars = 35,
            astronomyBriefing = "Astronomer Johannes Hevelius said one needed the eyes of a lynx to spot this quiet, faint constellation.",
            lifeLesson = "Sharp observation: noticing when someone is feeling left out and offering them a seat."
        ),
        Constellation(
            id = "leo_minor",
            name = "Leo Minor",
            englishTitle = "The Little Lion Cub",
            alphaStar = "Praecipua",
            emoji = "🐾",
            month = 3,
            requiredStars = 50,
            astronomyBriefing = "A playful celestial cub placed right above Leo the Great Lion, bounding through northern starlight.",
            lifeLesson = "Every great champion starts small. Keep learning and practicing your skills each day!"
        ),
        Constellation(
            id = "sextans",
            name = "Sextans",
            englishTitle = "The Astronomer's Sextant",
            alphaStar = "Alpha Sextantis",
            emoji = "📐",
            month = 3,
            requiredStars = 70,
            astronomyBriefing = "Named in honor of the precision navigational tool used to measure star altitudes across the heavens.",
            lifeLesson = "Measuring your progress helps you reach your goals. Celebrate every small step forward!"
        ),
        Constellation(
            id = "camelopardalis",
            name = "Camelopardalis",
            englishTitle = "The Tall Giraffe",
            alphaStar = "Beta Camelopardalis",
            emoji = "🦒",
            month = 3,
            requiredStars = 95,
            astronomyBriefing = "A giant northern constellation shaped like a gentle giraffe with its neck stretched reaching for the North Pole.",
            lifeLesson = "Stand tall, reach high, and keep your perspective calm and kind."
        ),

        // ================= MONTH 4: APRIL (7) — Spring Sky Voyage =================
        Constellation(
            id = "bootes",
            name = "Boötes",
            englishTitle = "The Herdsman",
            alphaStar = "Arcturus",
            emoji = "🌾",
            month = 4,
            requiredStars = 5,
            astronomyBriefing = "Boötes guards the Great Bear and features Arcturus, a blazing orange giant racing across the Milky Way.",
            lifeLesson = "Diligent care: looking after your pets, your room, and your family with proud devotion."
        ),
        Constellation(
            id = "virgo",
            name = "Virgo",
            englishTitle = "The Maiden of the Harvest",
            alphaStar = "Spica",
            emoji = "🌾",
            month = 4,
            requiredStars = 12,
            astronomyBriefing = "The second largest constellation in the sky, holding bright blue Spica and thousands of distant galaxies.",
            lifeLesson = "You reap what you sow: planting good habits today creates a rich harvest of happiness tomorrow."
        ),
        Constellation(
            id = "coma_berenices",
            name = "Coma Berenices",
            englishTitle = "Berenice's Golden Hair",
            alphaStar = "Diadem",
            emoji = "✨",
            month = 4,
            requiredStars = 22,
            astronomyBriefing = "Named after a queen's selfless act of love, this constellation contains the magnificent North Galactic Pole.",
            lifeLesson = "Generosity and selfless love are jewels that shine forever in the hearts of others."
        ),
        Constellation(
            id = "corvus",
            name = "Corvus",
            englishTitle = "The Clever Raven",
            alphaStar = "Gienah",
            emoji = "🦅",
            month = 4,
            requiredStars = 35,
            astronomyBriefing = "A compact, diamond-shaped quadrilateral of stars resting on the coils of Hydra the water serpent.",
            lifeLesson = "Ravens are famous for problem-solving. Use your brain and think through tricky situations!"
        ),
        Constellation(
            id = "crater",
            name = "Crater",
            englishTitle = "The Golden Cup",
            alphaStar = "Labrum",
            emoji = "🏆",
            month = 4,
            requiredStars = 50,
            astronomyBriefing = "Represents Apollo's mythical chalice, resting peacefully beside Corvus in the southern spring sky.",
            lifeLesson = "Keep your cup full of gratitude. When you appreciate what you have, joy overflows."
        ),
        Constellation(
            id = "hydra",
            name = "Hydra",
            englishTitle = "The Great Water Serpent",
            alphaStar = "Alphard",
            emoji = "🐍",
            month = 4,
            requiredStars = 70,
            astronomyBriefing = "The longest and largest constellation of all 88, stretching over a quarter of the way across the night sky.",
            lifeLesson = "Endurance! Big goals take patience and stretching over time, step by step."
        ),
        Constellation(
            id = "antlia",
            name = "Antlia",
            englishTitle = "The Air Pump",
            alphaStar = "Alpha Antliae",
            emoji = "💨",
            month = 4,
            requiredStars = 95,
            astronomyBriefing = "Created by astronomer Nicolas-Louis de Lacaille in the 1700s to celebrate scientific inventions.",
            lifeLesson = "Deep breaths: when emotions get high, pumping in calm air helps you make smart choices."
        ),

        // ================= MONTH 5: MAY (7) — Late Spring Explorers =================
        Constellation(
            id = "ursa_minor",
            name = "Ursa Minor",
            englishTitle = "The Little Bear",
            alphaStar = "Polaris",
            emoji = "⭐",
            month = 5,
            requiredStars = 5,
            astronomyBriefing = "Home to Polaris, the North Star! Because Earth's axis points directly at it, Polaris never moves in our sky.",
            lifeLesson = "Steady and reliable: being someone that family and friends can always count on."
        ),
        Constellation(
            id = "corona_borealis",
            name = "Corona Borealis",
            englishTitle = "The Northern Crown",
            alphaStar = "Alphecca",
            emoji = "👑",
            month = 5,
            requiredStars = 12,
            astronomyBriefing = "A dazzling semicircle of stars resembling a crown of diamonds worn by the mythological princess Ariadne.",
            lifeLesson = "True nobility is earned through kindness, sharing, and lifting up the people around you."
        ),
        Constellation(
            id = "canes_venatici",
            name = "Canes Venatici",
            englishTitle = "The Hunting Hounds",
            alphaStar = "Cor Caroli",
            emoji = "🐕",
            month = 5,
            requiredStars = 22,
            astronomyBriefing = "Home to the Whirlpool Galaxy (M51), a stunning spiral galaxy churning 23 million light years away.",
            lifeLesson = "Keep your loyalty and follow your nose toward good, uplifting activities every day."
        ),
        Constellation(
            id = "centaurus",
            name = "Centaurus",
            englishTitle = "The Wise Centaur",
            alphaStar = "Rigil Kentaurus & Proxima",
            emoji = "🏹",
            month = 5,
            requiredStars = 35,
            astronomyBriefing = "Hosts Proxima Centauri, the closest star to our Sun (4.2 light years), and the gigantic Omega Centauri cluster.",
            lifeLesson = "Wise Chiron was a teacher to heroes. Never stop asking questions and exploring knowledge."
        ),
        Constellation(
            id = "lupus",
            name = "Lupus",
            englishTitle = "The Noble Wolf",
            alphaStar = "Men",
            emoji = "🐺",
            month = 5,
            requiredStars = 50,
            astronomyBriefing = "An ancient constellation recognized by Ptolemy, positioned between the Centaur and Scorpius.",
            lifeLesson = "Wolves thrive by protecting their pack. Stand up for your family and protect one another."
        ),
        Constellation(
            id = "musca",
            name = "Musca",
            englishTitle = "The Busy Bee",
            alphaStar = "Alpha Muscae",
            emoji = "🐝",
            month = 5,
            requiredStars = 70,
            astronomyBriefing = "Positioned just beneath the Southern Cross, Musca contains the mysterious dark Coalsack Nebula.",
            lifeLesson = "Busy and cheerful: small daily efforts buzz together to make wonderful, sweet honey."
        ),
        Constellation(
            id = "chamaeleon",
            name = "Chamaeleon",
            englishTitle = "The Color Chameleon",
            alphaStar = "Alpha Chamaeleontis",
            emoji = "🦎",
            month = 5,
            requiredStars = 95,
            astronomyBriefing = "A faint circumpolar constellation that hides dark molecular clouds where infant stars are just igniting.",
            lifeLesson = "Adaptability: when plans change, take a deep breath, smile, and blend smoothly into the new plan."
        ),

        // ================= MONTH 6: JUNE (7) — Summer Solstice Gateway =================
        Constellation(
            id = "hercules",
            name = "Hercules",
            englishTitle = "The Heroic Champion",
            alphaStar = "Kornephoros",
            emoji = "🦸",
            month = 6,
            requiredStars = 5,
            astronomyBriefing = "Hercules contains the Great Globular Cluster (M13), a sphere of 300,000 ancient stars glowing in harmony.",
            lifeLesson = "Real strength isn't muscle; it's self-discipline, helping others, and finishing what you start."
        ),
        Constellation(
            id = "libra",
            name = "Libra",
            englishTitle = "The Scales of Justice",
            alphaStar = "Zubeneschamali",
            emoji = "⚖️",
            month = 6,
            requiredStars = 12,
            astronomyBriefing = "The only zodiac constellation representing an object rather than an animal or person, symbolizing balance.",
            lifeLesson = "Fair play: taking turns, following rules, and treating others the way you want to be treated."
        ),
        Constellation(
            id = "draco",
            name = "Draco",
            englishTitle = "The Celestial Dragon",
            alphaStar = "Thuban",
            emoji = "🐉",
            month = 6,
            requiredStars = 22,
            astronomyBriefing = "Thuban in Draco was the North Star when Egyptian pharaohs were building the Great Pyramids 4,500 years ago.",
            lifeLesson = "Tame your inner dragon! When anger flares up, calm breaths and kind words win every time."
        ),
        Constellation(
            id = "ophiuchus",
            name = "Ophiuchus",
            englishTitle = "The Healer",
            alphaStar = "Rasalhague",
            emoji = "⚕️",
            month = 6,
            requiredStars = 35,
            astronomyBriefing = "Depicted holding a serpent, Ophiuchus honors ancient healers and doctors who cured illnesses.",
            lifeLesson = "Healing words: offering an apology or comforting hug when someone is hurting heals hearts."
        ),
        Constellation(
            id = "serpens",
            name = "Serpens",
            englishTitle = "The Twin Serpent",
            alphaStar = "Unukalhai",
            emoji = "🐍",
            month = 6,
            requiredStars = 50,
            astronomyBriefing = "The only constellation split into two separate parts across the sky: Serpens Caput (head) and Cauda (tail).",
            lifeLesson = "Even when divided or separated from friends, strong bonds keep people connected."
        ),
        Constellation(
            id = "corona_australis",
            name = "Corona Australis",
            englishTitle = "The Southern Wreath",
            alphaStar = "Meridiana",
            emoji = "🌿",
            month = 6,
            requiredStars = 70,
            astronomyBriefing = "A delicate horseshoe arc of stars representing a laurel wreath awarded to poets and champions.",
            lifeLesson = "Celebrate the achievements of others as happily as you celebrate your own!"
        ),
        Constellation(
            id = "norma",
            name = "Norma",
            englishTitle = "The Carpenter's Level",
            alphaStar = "Gamma Normae",
            emoji = "📏",
            month = 6,
            requiredStars = 95,
            astronomyBriefing = "Norma represents the carpenter's right-angle ruler used to build sturdy structures that stand the test of time.",
            lifeLesson = "Build your character on a level foundation of truth, respect, and good manners."
        ),

        // ================= MONTH 7: JULY (7) — Summer Milky Way =================
        Constellation(
            id = "scorpius",
            name = "Scorpius",
            englishTitle = "The Ruby Scorpion",
            alphaStar = "Antares",
            emoji = "🦂",
            month = 7,
            requiredStars = 5,
            astronomyBriefing = "Anchored by Antares ('Rival of Mars'), a fiery red supergiant star with a curved tail of bright stars.",
            lifeLesson = "Watch your sting! Mean words hurt; choose sharp wit for learning and soft words for friends."
        ),
        Constellation(
            id = "sagittarius",
            name = "Sagittarius",
            englishTitle = "The Galactic Archer",
            alphaStar = "Kaus Australis",
            emoji = "🏹",
            month = 7,
            requiredStars = 12,
            astronomyBriefing = "Contains the famous 'Teapot' asterism. Looking toward Sagittarius is looking straight into the Milky Way's center!",
            lifeLesson = "Aim high! Set your sights on ambitious goals and keep your arrow of focus steady."
        ),
        Constellation(
            id = "ara",
            name = "Ara",
            englishTitle = "The Altar of Honor",
            alphaStar = "Beta Arae",
            emoji = "🕯️",
            month = 7,
            requiredStars = 22,
            astronomyBriefing = "An ancient Greek constellation where the gods swore sacred oaths of unity before entering great battles.",
            lifeLesson = "A promise is a promise. Keeping your word builds trust that lasts forever."
        ),
        Constellation(
            id = "telescopium",
            name = "Telescopium",
            englishTitle = "The Sky Telescope",
            alphaStar = "Alpha Telescopii",
            emoji = "🔭",
            month = 7,
            requiredStars = 35,
            astronomyBriefing = "Honors the invention of the telescope, the glass eye that opened up humanity's view of the cosmos.",
            lifeLesson = "Look deeper. People have wonderful stories and talents you only discover when you take time to look."
        ),
        Constellation(
            id = "circinus",
            name = "Circinus",
            englishTitle = "The Compass Divider",
            alphaStar = "Alpha Circini",
            emoji = "🧭",
            month = 7,
            requiredStars = 50,
            astronomyBriefing = "Represents the drafting compass used to draw circles and map out sea voyages across uncharted oceans.",
            lifeLesson = "Draw healthy circles: surround yourself with good friends who encourage you to do your best."
        ),
        Constellation(
            id = "triangulum_australe",
            name = "Triangulum Australe",
            englishTitle = "The Southern Triangle",
            alphaStar = "Atria",
            emoji = "🔺",
            month = 7,
            requiredStars = 70,
            astronomyBriefing = "An almost perfect equilateral triangle of bright stars guiding navigators sailing through southern seas.",
            lifeLesson = "Three pillars of character: honesty, empathy, and perseverance make you unbreakable."
        ),
        Constellation(
            id = "apus",
            name = "Apus",
            englishTitle = "The Bird of Paradise",
            alphaStar = "Alpha Apodis",
            emoji = "🪶",
            month = 7,
            requiredStars = 95,
            astronomyBriefing = "Named after the exotic, colorful birds of paradise that soar gracefully through forest canopies.",
            lifeLesson = "Express your unique colors and talents without fear. The world is richer when you are yourself!"
        ),

        // ================= MONTH 8: AUGUST (7) — The Great Summer Triangle =================
        Constellation(
            id = "lyra",
            name = "Lyra",
            englishTitle = "The Celestial Harp",
            alphaStar = "Vega",
            emoji = "🪕",
            month = 8,
            requiredStars = 5,
            astronomyBriefing = "Hosts sparkling blue-white Vega, the star that was photographed first by humans in 1850 and anchors the Summer Triangle.",
            lifeLesson = "Make your words sound like music. Uplifting words create harmony in your home."
        ),
        Constellation(
            id = "cygnus",
            name = "Cygnus",
            englishTitle = "The Northern Swan",
            alphaStar = "Deneb",
            emoji = "🦢",
            month = 8,
            requiredStars = 12,
            astronomyBriefing = "Glides gracefully down the Milky Way, featuring Deneb and Albireo, the most beautiful gold-and-blue binary star.",
            lifeLesson = "Grace under pressure: when things go wrong, stay calm and glide through challenges with poise."
        ),
        Constellation(
            id = "aquila",
            name = "Aquila",
            englishTitle = "The Soaring Eagle",
            alphaStar = "Altair",
            emoji = "🦅",
            month = 8,
            requiredStars = 22,
            astronomyBriefing = "Altair in Aquila spins so rapidly (every 9 hours) that its equator bulges outward into an oval shape.",
            lifeLesson = "Soar above petty squabbles. Keep your eyes on the big picture and fly high."
        ),
        Constellation(
            id = "vulpecula",
            name = "Vulpecula",
            englishTitle = "The Quick Fox",
            alphaStar = "Anser",
            emoji = "🦊",
            month = 8,
            requiredStars = 35,
            astronomyBriefing = "In 1967, Jocelyn Bell Burnell discovered the very first pulsar (rapidly flashing neutron star) inside Vulpecula!",
            lifeLesson = "Clever problem-solving: don't give up when a puzzle looks tricky; try a fresh angle!"
        ),
        Constellation(
            id = "sagitta",
            name = "Sagitta",
            englishTitle = "The Starlight Arrow",
            alphaStar = "Gamma Sagittae",
            emoji = "🏹",
            month = 8,
            requiredStars = 50,
            astronomyBriefing = "The third-smallest constellation in the entire sky, an arrow of stars flying silently through the summer Milky Way.",
            lifeLesson = "Small acts of kindness travel straight to someone's heart like an arrow of light."
        ),
        Constellation(
            id = "scutum",
            name = "Scutum",
            englishTitle = "The Shield of Honor",
            alphaStar = "Alpha Scuti",
            emoji = "🛡️",
            month = 8,
            requiredStars = 70,
            astronomyBriefing = "The only constellation named after a historical military figure (King John III Sobieski of Poland).",
            lifeLesson = "Shield your mind from negativity and screen distractions by focusing on real-world adventures."
        ),
        Constellation(
            id = "pavo",
            name = "Pavo",
            englishTitle = "The Proud Peacock",
            alphaStar = "Peacock",
            emoji = "🦚",
            month = 8,
            requiredStars = 95,
            astronomyBriefing = "Hosts Peacock star and the stunning spiral galaxy NGC 6744, which looks almost like a twin of our Milky Way.",
            lifeLesson = "Take proud joy in your accomplishments, while remaining humble and cheering on others."
        ),

        // ================= MONTH 9: SEPTEMBER (8) — Autumn Starlight =================
        Constellation(
            id = "pegasus",
            name = "Pegasus",
            englishTitle = "The Winged Horse",
            alphaStar = "Enif",
            emoji = "🐎",
            month = 9,
            requiredStars = 5,
            astronomyBriefing = "The Great Square of Pegasus dominates autumn skies. The first exoplanet orbiting a sun-like star (51 Pegasi b) was found here!",
            lifeLesson = "Let your imagination soar! When you believe in yourself, your dreams grow wings."
        ),
        Constellation(
            id = "andromeda",
            name = "Andromeda",
            englishTitle = "The Chained Princess",
            alphaStar = "Alpheratz",
            emoji = "🌌",
            month = 9,
            requiredStars = 12,
            astronomyBriefing = "Contains the Andromeda Galaxy (M31), the closest major galaxy to us, home to over one trillion stars!",
            lifeLesson = "You are capable of breaking free from bad habits through small daily decisions."
        ),
        Constellation(
            id = "delphinus",
            name = "Delphinus",
            englishTitle = "The Playful Dolphin",
            alphaStar = "Rotanev",
            emoji = "🐬",
            month = 9,
            requiredStars = 20,
            astronomyBriefing = "A cheerful pattern of stars that looks exactly like a dolphin leaping joyfully out of celestial waves.",
            lifeLesson = "Playfulness and joy make life fun for everyone. Bring a smile to the room wherever you go!"
        ),
        Constellation(
            id = "equuleus",
            name = "Equuleus",
            englishTitle = "The Little Foal",
            alphaStar = "Kitalpha",
            emoji = "🐴",
            month = 9,
            requiredStars = 32,
            astronomyBriefing = "The second-smallest constellation in the sky, said to be Celeris, the swift younger brother of winged Pegasus.",
            lifeLesson = "Every champion horse was once a little foal taking wobbly first steps. Be proud of trying!"
        ),
        Constellation(
            id = "lacerta",
            name = "Lacerta",
            englishTitle = "The Sun Lizard",
            alphaStar = "Alpha Lacertae",
            emoji = "🦎",
            month = 9,
            requiredStars = 48,
            astronomyBriefing = "A zigzag line of stars nicknamed the 'Little Cassiopeia', darting between Cygnus and Andromeda.",
            lifeLesson = "Stay quick on your feet: quick to help set the table, quick to tidy up, quick to laugh."
        ),
        Constellation(
            id = "grus",
            name = "Grus",
            englishTitle = "The Graceful Crane",
            alphaStar = "Alnair",
            emoji = "🦩",
            month = 9,
            requiredStars = 68,
            astronomyBriefing = "One of the 'Southern Birds' charted by Dutch navigators, flying peacefully beneath Pisces.",
            lifeLesson = "Cranes symbolize long life and peace. Treat your body well with healthy food, sleep, and exercise."
        ),
        Constellation(
            id = "tucana",
            name = "Tucana",
            englishTitle = "The Bright Toucan",
            alphaStar = "Alpha Tucanae",
            emoji = "🦜",
            month = 9,
            requiredStars = 90,
            astronomyBriefing = "Contains the Small Magellanic Cloud and 47 Tucanae, the second-brightest globular star cluster in our sky.",
            lifeLesson = "Celebrate diverse colors! Everyone has unique viewpoints and gifts to contribute."
        ),
        Constellation(
            id = "indus",
            name = "Indus",
            englishTitle = "The Deep Stargazer",
            alphaStar = "The Persian",
            emoji = "🏹",
            month = 9,
            requiredStars = 115,
            astronomyBriefing = "Contains Epsilon Indi, one of the closest stars to Earth with a pair of orbiting brown dwarf 'failed stars'.",
            lifeLesson = "Patience and focus: deep stargazing rewards those who wait calmly for the clouds to clear."
        ),

        // ================= MONTH 10: OCTOBER (8) — The Cosmic Royalty =================
        Constellation(
            id = "cassiopeia",
            name = "Cassiopeia",
            englishTitle = "The Queen's Throne",
            alphaStar = "Schedar",
            emoji = "👑",
            month = 10,
            requiredStars = 5,
            astronomyBriefing = "Instantly recognizable as a giant 'W' or 'M' in the northern sky, rotating proudly around the North Star.",
            lifeLesson = "True queens and kings lead with kindness and service rather than pride."
        ),
        Constellation(
            id = "cepheus",
            name = "Cepheus",
            englishTitle = "The Wise King",
            alphaStar = "Alderamin",
            emoji = "🤴",
            month = 10,
            requiredStars = 12,
            astronomyBriefing = "Shaped like a house, Cepheus holds Delta Cephei, the pulsating star used to measure distances to distant galaxies!",
            lifeLesson = "A good leader listens twice as much as they speak. Respect your family's wisdom."
        ),
        Constellation(
            id = "perseus",
            name = "Perseus",
            englishTitle = "The Gallant Hero",
            alphaStar = "Mirfak & Algol",
            emoji = "🗡️",
            month = 10,
            requiredStars = 20,
            astronomyBriefing = "Radiant point of the spectacular August Perseid meteor shower, when dozens of shooting stars streak across the sky.",
            lifeLesson = "Face your fears! The bravest heroes are the ones who feel afraid but still do the right thing."
        ),
        Constellation(
            id = "aries",
            name = "Aries",
            englishTitle = "The Golden Ram",
            alphaStar = "Hamal",
            emoji = "🐏",
            month = 10,
            requiredStars = 32,
            astronomyBriefing = "Symbolizes the legendary Golden Fleece of ancient mythology, marking the start of the ancient zodiac year.",
            lifeLesson = "Pioneer energy: be the first to lend a hand, the first to clean up, and the first to offer a smile."
        ),
        Constellation(
            id = "triangulum",
            name = "Triangulum",
            englishTitle = "The Northern Triangle",
            alphaStar = "Beta Trianguli",
            emoji = "📐",
            month = 10,
            requiredStars = 48,
            astronomyBriefing = "Holds the Triangulum Galaxy (M33), the third-largest member of our Local Group of galaxies after Andromeda and Milky Way.",
            lifeLesson = "Geometric clarity: clear honesty and simple truths keep life free of tangled drama."
        ),
        Constellation(
            id = "horologium",
            name = "Horologium",
            englishTitle = "The Pendulum Clock",
            alphaStar = "Alpha Horologii",
            emoji = "🕰️",
            month = 10,
            requiredStars = 68,
            astronomyBriefing = "Named to honor Christiaan Huygens' invention of the accurate pendulum clock that synchronized human time.",
            lifeLesson = "Time management: doing homework and chores on time gives you hours of stress-free play!"
        ),
        Constellation(
            id = "reticulum",
            name = "Reticulum",
            englishTitle = "The Precision Crosshairs",
            alphaStar = "Alpha Reticuli",
            emoji = "🎯",
            month = 10,
            requiredStars = 90,
            astronomyBriefing = "Represents the reticle or crosshairs inside telescope eyepieces used to measure precise star locations.",
            lifeLesson = "Keep your attention centered on what matters most: love, kindness, and honest effort."
        ),
        Constellation(
            id = "hydrus",
            name = "Hydrus",
            englishTitle = "The Little Water Snake",
            alphaStar = "Beta Hydri",
            emoji = "🌊",
            month = 10,
            requiredStars = 115,
            astronomyBriefing = "A southern counterpart to giant Hydra, swimming between the Magellanic Clouds near the South Pole.",
            lifeLesson = "Stay flexible! Like water flowing around river rocks, adapt gently to whatever the day brings."
        ),

        // ================= MONTH 11: NOVEMBER (8) — The Celestial Waters =================
        Constellation(
            id = "phoenix",
            name = "Phoenix",
            englishTitle = "The Rising Firebird",
            alphaStar = "Ankaa",
            emoji = "🔥",
            month = 11,
            requiredStars = 5,
            astronomyBriefing = "Named after the mythical immortal bird that rises reborn from stardust with feathers of gold and flame.",
            lifeLesson = "Resilience: when you make a mistake, don't stay down! Rise up, learn from it, and shine brighter."
        ),
        Constellation(
            id = "pisces",
            name = "Pisces",
            englishTitle = "The Twin Fishes",
            alphaStar = "Alrescha",
            emoji = "🐟",
            month = 11,
            requiredStars = 12,
            astronomyBriefing = "Two fish tied together by a glittering ribbon of stars meeting at Alrescha ('The Cord').",
            lifeLesson = "Connected empathy: feeling what someone else feels and offering a supportive hand."
        ),
        Constellation(
            id = "cetus",
            name = "Cetus",
            englishTitle = "The Great Cosmic Whale",
            alphaStar = "Mira & Diphda",
            emoji = "🐋",
            month = 11,
            requiredStars = 20,
            astronomyBriefing = "Holds Mira 'The Wonderful', a pulsing variable star that grows 250 times brighter and dimmer over 332 days!",
            lifeLesson = "Deep ocean calmness: breathe deeply and keep your thoughts peaceful even in stormy moments."
        ),
        Constellation(
            id = "eridanus",
            name = "Eridanus",
            englishTitle = "The Celestial River",
            alphaStar = "Achernar",
            emoji = "🌊",
            month = 11,
            requiredStars = 32,
            astronomyBriefing = "A winding celestial river flowing all the way from Orion's foot down to bright blue Achernar in southern skies.",
            lifeLesson = "Life is a river of continuous learning. Keep flowing smoothly forward without looking back."
        ),
        Constellation(
            id = "fornax",
            name = "Fornax",
            englishTitle = "The Chemical Furnace",
            alphaStar = "Dalim",
            emoji = "🧪",
            month = 11,
            requiredStars = 48,
            astronomyBriefing = "Contains the famous Fornax Galaxy Cluster, where the Hubble Space Telescope photographed the deepest universe views.",
            lifeLesson = "Curiosity and science! Trying experiments and discovering how things work sparks wonder."
        ),
        Constellation(
            id = "sculptor",
            name = "Sculptor",
            englishTitle = "The Artist's Studio",
            alphaStar = "Alpha Sculptoris",
            emoji = "🎨",
            month = 11,
            requiredStars = 68,
            astronomyBriefing = "Contains the Sculptor Galaxy (NGC 253), an intense starburst galaxy churning out baby stars at high speed.",
            lifeLesson = "You are the artist of your own life. Shape every day with pride, integrity, and warmth."
        ),
        Constellation(
            id = "microscopium",
            name = "Microscopium",
            englishTitle = "The Microscope",
            alphaStar = "Gamma Microscopii",
            emoji = "🔬",
            month = 11,
            requiredStars = 90,
            astronomyBriefing = "Commemorates the microscope, which revealed the invisible world of cells, microbes, and tiny wonders.",
            lifeLesson = "Notice the tiny miracles: a bug on a leaf, a warm hug, a kind word. The small things are the big things."
        ),
        Constellation(
            id = "mensa",
            name = "Mensa",
            englishTitle = "The Table Mountain",
            alphaStar = "Alpha Mensae",
            emoji = "⛰️",
            month = 11,
            requiredStars = 115,
            astronomyBriefing = "Named after Table Mountain in Cape Town, South Africa, and the only constellation named after a real mountain on Earth!",
            lifeLesson = "Be solid as a mountain. When peer pressure pushes you, stand firm in doing what is right."
        ),

        // ================= MONTH 12: DECEMBER (8) — Year-End Champions =================
        Constellation(
            id = "capricornus",
            name = "Capricornus",
            englishTitle = "The Sea Goat",
            alphaStar = "Deneb Algedi",
            emoji = "🐐",
            month = 12,
            requiredStars = 5,
            astronomyBriefing = "One of the oldest recorded constellations, depicted on Babylonian tablets over 3,000 years ago as a climber.",
            lifeLesson = "Determination: goats climb the steepest peaks one careful hoof at a time. Keep climbing!"
        ),
        Constellation(
            id = "aquarius",
            name = "Aquarius",
            englishTitle = "The Water Bearer",
            alphaStar = "Sadalsuud",
            emoji = "🏺",
            month = 12,
            requiredStars = 12,
            astronomyBriefing = "Depicted pouring a stream of celestial water into the mouth of Piscis Austrinus, source of life and renewal.",
            lifeLesson = "Generosity: pouring out water and refreshments to others brings refreshment to your own heart."
        ),
        Constellation(
            id = "piscis_austrinus",
            name = "Piscis Austrinus",
            englishTitle = "The Southern Fish",
            alphaStar = "Fomalhaut",
            emoji = "🐠",
            month = 12,
            requiredStars = 20,
            astronomyBriefing = "Contains sparkling Fomalhaut ('The Solitary Star'), surrounded by a dusty debris ring like the Eye of Sauron.",
            lifeLesson = "Be comfortable standing out. You don't need to follow the crowd to be brilliant."
        ),
        Constellation(
            id = "crux",
            name = "Crux",
            englishTitle = "The Southern Cross",
            alphaStar = "Acrux",
            emoji = "✝️",
            month = 12,
            requiredStars = 32,
            astronomyBriefing = "The smallest of all 88 constellations, yet the most iconic in the Southern Hemisphere, guiding sailors for centuries.",
            lifeLesson = "Size doesn't measure impact! Small, consistent acts of kindness shine across the world."
        ),
        Constellation(
            id = "volans",
            name = "Volans",
            englishTitle = "The Flying Fish",
            alphaStar = "Gamma Volantis",
            emoji = "🐟",
            month = 12,
            requiredStars = 48,
            astronomyBriefing = "Inspired by tropical flying fish that launch out of the ocean and glide over waves to escape predators.",
            lifeLesson = "Leap over obstacles! When something feels impossible, take a leap of faith and glide with joy."
        ),
        Constellation(
            id = "dorado",
            name = "Dorado",
            englishTitle = "The Golden Dolphin Fish",
            alphaStar = "Alpha Doradus",
            emoji = "🐬",
            month = 12,
            requiredStars = 68,
            astronomyBriefing = "Holds the Large Magellanic Cloud and the Tarantula Nebula, the most energetic star-forming region in our local universe!",
            lifeLesson = "Golden enthusiasm: approach your school projects and sports with bright, sunny energy."
        ),
        Constellation(
            id = "pyxis",
            name = "Pyxis",
            englishTitle = "The Mariner's Compass",
            alphaStar = "Alpha Pyxidis",
            emoji = "🧭",
            month = 12,
            requiredStars = 90,
            astronomyBriefing = "Represents the nautical magnetic compass that guided sailors safely through dark, foggy nights to safe harbor.",
            lifeLesson = "Inner moral compass: whenever you aren't sure what to do, let kindness and honesty guide you."
        ),
        Constellation(
            id = "octans",
            name = "Octans",
            englishTitle = "The South Polar Navigator",
            alphaStar = "Polaris Australis",
            emoji = "🌐",
            month = 12,
            requiredStars = 115,
            astronomyBriefing = "Marks the true South Celestial Pole of Earth, anchoring all rotating stars in the southern hemisphere.",
            lifeLesson = "An anchor of peace: being the steady, comforting person who brings harmony to your home."
        )
    )

    fun getConstellationsForMonth(month: Int): List<Constellation> {
        val safeMonth = month.coerceIn(1, 12)
        return all88.filter { it.month == safeMonth }.sortedBy { it.requiredStars }
    }

    fun getUnlockedForMonth(month: Int, netStars: Int): List<Constellation> {
        return getConstellationsForMonth(month).filter { netStars >= it.requiredStars }
    }

    fun getNextMilestone(month: Int, netStars: Int): Constellation? {
        return getConstellationsForMonth(month).firstOrNull { netStars < it.requiredStars }
    }

    fun getHighestUnlocked(month: Int, netStars: Int): Constellation? {
        return getConstellationsForMonth(month).lastOrNull { netStars >= it.requiredStars }
    }

    fun findById(id: String): Constellation? {
        return all88.find { it.id.equals(id, ignoreCase = true) }
    }
}
