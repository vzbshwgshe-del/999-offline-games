package com.example.data

object OfflineContent {
    // 5-letter target words for Word Guess & general word games
    val words5: List<String> = listOf(
        "APPLE", "BRAIN", "CHESS", "CLOUD", "CRANE", "DANCE", "DREAM", "EAGLE", "EMBER", "FLAME",
        "FLASH", "FOCUS", "FROST", "GHOST", "GLIDE", "GLOBE", "GRACE", "GRAND", "HEART", "HONEY",
        "INDEX", "IVORY", "JOKER", "JUDGE", "KNIFE", "LASER", "LIGHT", "LOGIC", "LUCKY", "MAGIC",
        "METAL", "MUSIC", "NEXUS", "NIGHT", "NOBLE", "NORTH", "OCEAN", "ORBIT", "PAINT", "PANEL",
        "PEARL", "PHONE", "PILOT", "PIXEL", "PLANT", "POWER", "PRISM", "PULSE", "QUEEN", "QUEST",
        "QUICK", "RADIO", "RIVER", "ROBOT", "ROYAL", "SCALE", "SCORE", "SCOUT", "SHADE", "SHARK",
        "SHINE", "SHOCK", "SMART", "SMILE", "SNAKE", "SOLAR", "SOUND", "SPACE", "SPARK", "SPEED",
        "SPICE", "STACK", "STAGE", "START", "STEAM", "STEEL", "STONE", "STORM", "STORY", "SUGAR",
        "SUPER", "SWING", "TABLE", "TEMPO", "TIGER", "TIMER", "TOWER", "TRACK", "TRAIL", "TRAIN",
        "TRUST", "TURBO", "ULTRA", "UNITY", "VALVE", "VALUE", "VAULT", "VIVID", "VOICE", "WATCH",
        "WATER", "WHEEL", "WORLD", "YOUTH", "ZEBRA"
    )

    // Broader word sets for Hangman, Scramble, Word Search, Missing Letter
    val generalWords: List<Pair<String, String>> = listOf(
        "GALAXY" to "Space", "PLANET" to "Space", "COMET" to "Space", "NEBULA" to "Space",
        "ORBIT" to "Space", "ROCKET" to "Space", "METEOR" to "Space", "SATURN" to "Space",
        "PUZZLE" to "Games", "ARCADE" to "Games", "TROPHY" to "Games", "JOYSTICK" to "Games",
        "KNIGHT" to "Games", "BISHOP" to "Games", "CASTLE" to "Games", "STREAK" to "Games",
        "JUNGLE" to "Nature", "CANYON" to "Nature", "GLACIER" to "Nature", "ISLAND" to "Nature",
        "FOREST" to "Nature", "THUNDER" to "Nature", "BREEZE" to "Nature", "DESERT" to "Nature",
        "PYTHON" to "Animals", "FALCON" to "Animals", "DOLPHIN" to "Animals", "PANTHER" to "Animals",
        "TURTLE" to "Animals", "BADGER" to "Animals", "JAGUAR" to "Animals", "SALMON" to "Animals",
        "PRISM" to "Science", "PHOTON" to "Science", "MAGNET" to "Science", "ATOMIC" to "Science",
        "CARBON" to "Science", "QUARTZ" to "Science", "ENERGY" to "Science", "OXYGEN" to "Science",
        "GUITAR" to "Music", "RHYTHM" to "Music", "MELODY" to "Music", "VIOLIN" to "Music",
        "CHORD" to "Music", "TEMPO" to "Music", "SYNTH" to "Music", "OCTAVE" to "Music"
    )

    // Anagram Blitz & Spelling Bee challenges
    data class AnagramSet(val letters: String, val validWords: Set<String>, val center: Char = letters[0])

    val anagramSets: List<AnagramSet> = listOf(
        AnagramSet(
            "PLANET",
            setOf("PLAN", "PLANE", "PLANET", "PLANT", "PALE", "PANE", "PANT", "PATE", "PEAL", "PEAT", "PELT", "LATE", "LANE", "LEAN", "LEAP", "LENT", "NEAT", "TALE", "TAPE", "TEAL", "TEN", "TAN", "TAP", "TEA", "PEN", "PET", "PAT", "PAN", "PAL", "APE", "ANT", "ATE", "ALE", "LAP", "LET", "NET", "NAP"),
            'A'
        ),
        AnagramSet(
            "STREAM",
            setOf("STREAM", "MASTER", "STARE", "SMART", "STEAM", "TAMER", "TEAMS", "MEATS", "MATES", "RATES", "ASTER", "ARMS", "ARTS", "EARS", "EAST", "EATS", "MARS", "MAST", "MATE", "MEAT", "RAMS", "RATE", "REST", "SAME", "SEAM", "SEAR", "SEAT", "STAR", "STEM", "TAME", "TEAM", "TEAR", "TERM", "TRAM", "ARE", "ARM", "ART", "EAR", "EAT", "ERA", "MAT", "RAM", "RAT", "SAT", "SEA", "SET", "TAR", "TEA"),
            'E'
        ),
        AnagramSet(
            "GARDEN",
            setOf("GARDEN", "DANGER", "GANDER", "RANGED", "GRADE", "RANGE", "GRAND", "ANGER", "AGED", "DARE", "DARN", "DEAR", "DRAG", "EARN", "GEAR", "GNAR", "GRAD", "NEAR", "NERD", "RAGE", "RANG", "READ", "REND", "AGE", "AND", "ARE", "DEN", "EAR", "END", "ERA", "NAG", "RAG", "RAN", "RED"),
            'A'
        ),
        AnagramSet(
            "SILVER",
            setOf("SILVER", "LIVERS", "SLIVER", "LIVES", "EVILS", "RILES", "VEILS", "ISLE", "LEIS", "LIES", "LIVE", "RISE", "SIRE", "SLIM", "VEIL", "VILE", "EVIL", "IRE", "LIE", "REV", "SIR", "VIE"),
            'I'
        ),
        AnagramSet(
            "CASTLE",
            setOf("CASTLE", "CLEATS", "LACE", "CASE", "CAST", "CATS", "EAST", "EATS", "LATE", "LAST", "SALE", "SALT", "SEAT", "SLAT", "TALE", "TEAL", "SCALE", "STALE", "STEAL", "LEAST", "SLATE", "TALES", "CASTE", "CLEAT", "ACT", "ALE", "ATE", "CAT", "EAT", "LET", "SAT", "SEA", "SET", "TEA"),
            'A'
        )
    )

    val beeSets: List<AnagramSet> = listOf(
        AnagramSet("TPLANEC", setOf("PLAN", "PLANE", "PLANET", "PLANT", "PALE", "PANE", "PANT", "PATE", "PEAL", "PEAT", "PELT", "CAPE", "CASE", "CLEAN", "PLACE", "PLATE", "ENACT", "LANCE", "NEAT", "TALE", "TAPE", "TEAL", "ACE", "ACT", "ALE", "ANT", "APE", "ATE", "CAN", "CAP", "CAT", "EAR", "EAT", "LAP", "NAP", "PAN", "PAT", "PEA", "TAP", "TAN", "TEA"), 'A'),
        AnagramSet("RSTMALO", setOf("STORM", "SOLAR", "MOLAR", "ROAST", "SMART", "ALMOST", "MORTAL", "STOLEN", "ARTS", "LAST", "LOST", "MARS", "MAST", "MOAT", "MOST", "OARS", "RAMS", "ROAM", "SALT", "SLAM", "SLOT", "SOAR", "SORT", "STAR", "TRAM", "ARM", "ART", "MAR", "MAT", "OAR", "RAM", "RAT", "ROT", "SAT", "TAR"), 'R'),
        AnagramSet("GNEIDLR", setOf("RING", "GRIND", "GLIDE", "GLIDER", "RIDGE", "DINER", "REIGN", "LINGER", "DRILL", "GRILL", "GIRL", "GRID", "DIRE", "DINE", "LIED", "LINE", "NERD", "RIDE", "RIND", "DIG", "DIN", "END", "GIN", "IRE", "LED", "LEG", "LID", "LIE", "RED", "RID", "RIG"), 'I')
    )

    data class TriviaQ(val category: String, val question: String, val options: List<String>, val answerIndex: Int)

    val triviaQuestions: List<TriviaQ> = listOf(
        TriviaQ("Science", "Which planet has the most prominent ring system?", listOf("Mars", "Saturn", "Venus", "Mercury"), 1),
        TriviaQ("Science", "What is the chemical symbol for Gold?", listOf("Ag", "Gd", "Au", "Go"), 2),
        TriviaQ("Science", "How many bones are in the adult human body?", listOf("186", "206", "226", "256"), 1),
        TriviaQ("Science", "Which gas makes up roughly 78% of Earth's atmosphere?", listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Argon"), 2),
        TriviaQ("Science", "What is the hardest naturally occurring mineral?", listOf("Quartz", "Corundum", "Diamond", "Topaz"), 2),
        TriviaQ("Science", "Which part of a cell contains its DNA?", listOf("Ribosome", "Nucleus", "Membrane", "Vacuole"), 1),
        TriviaQ("Geo", "Which ocean is the largest on Earth?", listOf("Atlantic", "Indian", "Arctic", "Pacific"), 3),
        TriviaQ("Geo", "What is the capital city of Japan?", listOf("Kyoto", "Osaka", "Tokyo", "Sapporo"), 2),
        TriviaQ("Geo", "Which continent has the most countries?", listOf("Asia", "Africa", "Europe", "South America"), 1),
        TriviaQ("Geo", "Which river flows through Cairo, Egypt?", listOf("Tigris", "Congo", "Nile", "Amazon"), 2),
        TriviaQ("Geo", "Mount Everest lies on the border of Nepal and which region?", listOf("Tibet (China)", "India", "Bhutan", "Pakistan"), 0),
        TriviaQ("Geo", "Which country is known as the Land of Fire and Ice?", listOf("Norway", "Iceland", "New Zealand", "Chile"), 1),
        TriviaQ("Tech", "What does CPU stand for?", listOf("Central Process Unit", "Central Processing Unit", "Core Power Utility", "Control Program Unit"), 1),
        TriviaQ("Tech", "How many bits are in one standard byte?", listOf("4", "8", "16", "32"), 1),
        TriviaQ("Tech", "Who is credited with inventing the World Wide Web?", listOf("Bill Gates", "Tim Berners-Lee", "Steve Wozniak", "Alan Turing"), 1),
        TriviaQ("Tech", "Which language is used primarily for Android Jetpack Compose?", listOf("Swift", "Kotlin", "Ruby", "PHP"), 1),
        TriviaQ("Tech", "What does RAM stand for?", listOf("Read Access Memory", "Rapid Array Module", "Random Access Memory", "Runtime Active Memory"), 2),
        TriviaQ("History", "In what year did humans first land on the Moon?", listOf("1965", "1969", "1972", "1975"), 1),
        TriviaQ("History", "Which ancient wonder stood in Alexandria, Egypt?", listOf("Colossus", "Hanging Gardens", "Lighthouse", "Statue of Zeus"), 2),
        TriviaQ("History", "Which empire built Machu Picchu?", listOf("Aztec", "Maya", "Inca", "Olmec"), 2),
        TriviaQ("History", "The Gutenberg press revolutionized the printing of what?", listOf("Coins", "Books", "Textiles", "Maps"), 1),
        TriviaQ("Games", "How many squares are on a standard chessboard?", listOf("49", "56", "64", "81"), 2),
        TriviaQ("Games", "In Blackjack, what is the best possible two-card hand?", listOf("19", "20", "21", "22"), 2),
        TriviaQ("Games", "How many pips are on a standard six-sided die in total?", listOf("18", "21", "24", "27"), 1),
        TriviaQ("Math", "What is the value of Pi rounded to two decimal places?", listOf("3.12", "3.14", "3.16", "3.18"), 1),
        TriviaQ("Math", "What is the only even prime number?", listOf("0", "2", "4", "6"), 1),
        TriviaQ("Math", "What is the sum of interior angles of a triangle?", listOf("90°", "180°", "270°", "360°"), 1),
        TriviaQ("Nature", "Which mammal is capable of true sustained flight?", listOf("Flying Squirrel", "Sugar Glider", "Bat", "Colugo"), 2),
        TriviaQ("Nature", "Which animal has three hearts and blue blood?", listOf("Dolphin", "Octopus", "Shark", "Whale"), 1),
        TriviaQ("Space", "What is the closest star to Earth after the Sun?", listOf("Sirius", "Betelgeuse", "Proxima Centauri", "Vega"), 2)
    )

    val trueFalseFacts: List<Pair<String, Boolean>> = listOf(
        "Honey never spoils when stored properly in a sealed jar." to true,
        "Venus is the hottest planet in our solar system." to true,
        "Bats are completely blind." to false,
        "The Great Wall of China is easily visible from the Moon." to false,
        "Sound travels faster in water than in air." to true,
        "Goldfish only have a three-second memory." to false,
        "Octopuses have three hearts." to true,
        "A leap year always occurs every 4 years with no exceptions." to false,
        "Lightning is hotter than the surface of the Sun." to true,
        "Bananas are botanically classified as berries." to true,
        "Sharks are mammals." to false,
        "Water boils at 100°C at standard sea-level pressure." to true,
        "The Eiffel Tower grows taller in hot summer weather." to true,
        "Penguins live naturally in the Arctic North Pole." to false,
        "Mount Kilimanjaro is located in Tanzania." to true,
        "Humans share about 98% of their DNA with chimpanzees." to true,
        "A triangle can have two right angles in flat Euclidean geometry." to false,
        "Light from the Sun takes about 8 minutes to reach Earth." to true,
        "Diamonds are made of compressed carbon atoms." to true,
        "The Sahara is the largest desert on Earth if counting polar deserts." to false,
        "An adult human has more bones than a newborn baby." to false,
        "Mercury is the smallest planet in our solar system." to true,
        "Spiders are classified as insects." to false,
        "Every prime number greater than 2 is odd." to true,
        "The Pacific Ocean covers more area than all land combined." to true,
        "Caffeine speeds up the freezing of water." to false
    )

    data class OddOnePuzzle(val items: List<String>, val oddIndex: Int, val reason: String)

    val oddOnePuzzles: List<OddOnePuzzle> = listOf(
        OddOnePuzzle(listOf("Apple", "Mango", "Carrot", "Peach"), 2, "Carrot is a vegetable"),
        OddOnePuzzle(listOf("Mars", "Venus", "Pluto", "Jupiter"), 2, "Pluto is a dwarf planet"),
        OddOnePuzzle(listOf("2", "4", "7", "8"), 2, "7 is odd"),
        OddOnePuzzle(listOf("Triangle", "Square", "Circle", "Pentagon"), 2, "Circle has no straight sides"),
        OddOnePuzzle(listOf("Piano", "Guitar", "Violin", "Harp"), 0, "Piano is percussion/keyboard"),
        OddOnePuzzle(listOf("Eagle", "Falcon", "Penguin", "Hawk"), 2, "Penguin cannot fly"),
        OddOnePuzzle(listOf("Copper", "Gold", "Silver", "Glass"), 3, "Glass is not a metal"),
        OddOnePuzzle(listOf("9", "16", "25", "30"), 3, "30 is not a perfect square"),
        OddOnePuzzle(listOf("Paris", "Rome", "Berlin", "Brazil"), 3, "Brazil is a country"),
        OddOnePuzzle(listOf("Red", "Blue", "Yellow", "Soft"), 3, "Soft is not a color"),
        OddOnePuzzle(listOf("3", "5", "9", "11"), 2, "9 is not prime"),
        OddOnePuzzle(listOf("Shark", "Tuna", "Salmon", "Whale"), 3, "Whale is a mammal"),
        OddOnePuzzle(listOf("Pawn", "Rook", "Dice", "Bishop"), 2, "Dice is not a chess piece"),
        OddOnePuzzle(listOf("Watt", "Volt", "Amp", "Gram"), 3, "Gram measures mass"),
        OddOnePuzzle(listOf("Byte", "Pixel", "Bit", "Nibble"), 1, "Pixel is display unit"),
        OddOnePuzzle(listOf("North", "East", "Left", "South"), 2, "Left is relative, not cardinal"),
        OddOnePuzzle(listOf("Cyan", "Teal", "Aqua", "Crimson"), 3, "Crimson is a shade of red"),
        OddOnePuzzle(listOf("Oak", "Pine", "Fern", "Maple"), 2, "Fern is not a tree")
    )

    // Pre-verified 9x9 Sudoku puzzles (0 = blank) paired with solutions
    val sudokuPuzzles: List<Pair<String, String>> = listOf(
        "530070000600195000098000060800060003400803001700020006060000280000419005000080079" to
            "534678912672195348198342567859761423426853791713924856961537284287419635345286179",
        "003020600900305001001806400008102900700000008006708200002609500800203009005010300" to
            "483921657967345821251876493548132976729564138136798245372689514814253769695417382",
        "200080300060070084030500209000105408000000000402706000301007040720040060004010003" to
            "245981376169273584837564219976125438513498627482736951391657842728349165654812793"
    )

    // Nonogram 5x5 binary patterns (name to 25-char pattern)
    val nonogramLevels: List<Pair<String, String>> = listOf(
        "Heart" to "0101011111111110111000100",
        "Smile" to "0101001010000001000101110",
        "Arrow" to "0010001110101010010000100",
        "Diamond" to "0010001110111110111000100",
        "Cross" to "0010000100111110010000100",
        "House" to "0010001110111111010111111",
        "Crown" to "1010110101111111111111111",
        "Invader" to "1000101110111111010101010"
    )

    // Sokoban levels (# wall, . target, $ box, @ player, * box on target, + player on target)
    val sokobanLevels: List<List<String>> = listOf(
        listOf(
            "######",
            "# .  #",
            "# $  #",
            "# @$ #",
            "# .  #",
            "######"
        ),
        listOf(
            "#######",
            "#     #",
            "# .$. #",
            "#  @  #",
            "# .$  #",
            "#     #",
            "#######"
        ),
        listOf(
            "#######",
            "#..   #",
            "# # $ #",
            "# @$  #",
            "#   # #",
            "#     #",
            "#######"
        ),
        listOf(
            "#######",
            "# . . #",
            "# # # #",
            "# $ $ #",
            "#  @  #",
            "#  .  #",
            "#  $  #",
            "#######"
        )
    )
}
