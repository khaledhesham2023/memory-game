package com.khaledamin.memorygame.presentation.theme

import com.khaledamin.memorygame.utils.enums.Environments

data class CardFace(
    val symbol: String,
    val label: String
)

private fun faces(vararg entries: String) : List<CardFace> = entries.map {
    CardFace(symbol = it.substringBefore(' '), label = it.substringAfter(' '))
}

private val desertFaces = faces(
    "🌵 Cactus", "🐪 Camel", "☀️ Sun", "🦂 Scorpion", "🐍 Snake",
    "🦎 Lizard", "🌴 Palm tree", "🐢 Tortoise", "⛺ Tent", "🏺 Clay jar",
    "🦅 Eagle", "💎 Gem", "🗝️ Old key", "👑 Crown", "🌙 Moon",
    "🐎 Horse", "💀 Skull", "🕌 Mosque", "⏳ Hourglass", "🔥 Campfire"
)

private val candyFaces = faces(
    "🍭 Lollipop", "🍬 Candy", "🍫 Chocolate", "🍩 Donut", "🍪 Cookie",
    "🎂 Birthday cake", "🍰 Cake slice", "🍦 Ice cream cone", "🍨 Ice cream bowl", "🍮 Custard",
    "🍯 Honey", "🍓 Strawberry", "🍒 Cherries", "🍿 Popcorn", "🍡 Dango",
    "🥞 Pancakes", "🍉 Watermelon", "🍌 Banana", "🍇 Grapes", "🥛 Milk"
)

private val oceanFaces = faces(
    "🐠 Tropical fish", "🐡 Pufferfish", "🐙 Octopus", "🦀 Crab", "🐚 Shell",
    "🐬 Dolphin", "🐳 Whale", "🦈 Shark", "🦑 Squid", "🦐 Shrimp",
    "🐢 Turtle", "⚓ Anchor", "⛵ Sailboat", "🏝️ Island", "🚢 Ship",
    "🎣 Fishing rod", "🏄 Surfer", "🐧 Penguin", "🛶 Canoe", "💧 Water drop"
)

private val spaceFaces = faces(
    "🚀 Rocket", "🛰️ Satellite", "🌍 Earth", "🌙 Crescent moon", "⭐ Star",
    "☄️ Comet", "👽 Alien", "👾 Space monster", "🔭 Telescope", "🌞 Sun",
    "🌕 Full moon", "📡 Antenna", "🤖 Robot", "🔦 Flashlight", "⚡ Energy bolt",
    "🕳️ Black hole", "💫 Swirling star", "🔋 Battery", "⏱️ Stopwatch", "🗺️ Star map"
)

private val volcanoFaces = faces(
    "🔥 Fire", "💥 Explosion", "☄️ Meteor", "🌡️ Thermometer", "🚒 Fire engine",
    "🕯️ Candle", "💣 Bomb", "🐉 Dragon", "🌶️ Chili pepper", "☀️ Sun",
    "⚡ Lightning", "🍖 Roasted meat", "👹 Ogre", "🔔 Bell", "♨️ Hot spring",
    "💨 Smoke", "🚨 Siren", "🌪️ Tornado", "🚁 Helicopter", "⛏️ Pickaxe"
)

private val forestFaces = faces(
    "🍄 Mushroom", "🍁 Maple leaf", "🍃 Leaves", "🦊 Fox", "🐻 Bear",
    "🦉 Owl", "🐿️ Chipmunk", "🦌 Deer", "🐰 Rabbit", "🐺 Wolf",
    "🐝 Bee", "🦋 Butterfly", "🐛 Caterpillar", "🐞 Ladybug", "🌰 Chestnut",
    "🕷️ Spider", "🐗 Boar", "🌻 Sunflower", "🍀 Clover", "🏕️ Campsite"
)

private val factoryFaces = faces(
    "⚙️ Gear", "🔧 Wrench", "🔨 Hammer", "🔩 Nut and bolt", "⛓️ Chains",
    "🚚 Truck", "🏗️ Crane", "🔌 Plug", "💡 Light bulb", "🔋 Battery",
    "🤖 Robot", "📦 Box", "🛢️ Oil drum", "🚜 Tractor", "🔦 Flashlight",
    "🗜️ Clamp", "🚧 Barrier", "📏 Ruler", "🚂 Locomotive", "🔑 Key"
)

private val snowFaces = faces(
    "⛄ Snowman", "🐧 Penguin", "🎿 Skis", "⛸️ Ice skate", "🏂 Snowboarder",
    "🏔️ Snowy mountain", "🎄 Christmas tree", "🎅 Santa", "☕ Hot drink", "🦌 Reindeer",
    "🔔 Bell", "🎁 Gift", "🏠 Cabin", "🌨️ Snow cloud", "🕯️ Candle",
    "⭐ Star", "🐺 Wolf", "🏒 Ice hockey", "👢 Boot", "🍪 Cookie"
)

private val swampFaces = faces(
    "🐸 Frog", "🐍 Snake", "🌙 Moon", "🐢 Turtle", "🐌 Snail",
    "🕷️ Spider", "🦇 Bat", "🦆 Duck", "🌿 Swamp plant", "🍄 Mushroom",
    "🐟 Fish", "🕸️ Spider web", "🐀 Rat", "🛶 Canoe", "🐛 Caterpillar",
    "🌧️ Rain cloud", "🌾 Reeds", "🦉 Owl", "👻 Ghost", "🐜 Ant"
)

private val dreamFaces = faces(
    "🌙 Moon", "⭐ Star", "☁️ Cloud", "🦄 Unicorn", "🌈 Rainbow",
    "🎈 Balloon", "🔮 Crystal ball", "✨ Sparkles", "🏰 Castle", "🎠 Carousel",
    "🛏️ Bed", "👼 Angel", "🎵 Music note", "🦋 Butterfly", "👑 Crown",
    "💖 Sparkling heart", "🌸 Blossom", "🐑 Sheep", "🗝️ Old key", "🎪 Circus tent"
)

private val mountainFaces = faces(
    "🦅 Eagle", "🐐 Goat", "🏕️ Campsite", "🚠 Cable car", "🌲 Pine tree",
    "🐻 Bear", "🎒 Backpack", "🗺️ Map", "🔦 Flashlight", "⛏️ Pickaxe",
    "🚵 Mountain biker", "❄️ Snowflake", "☁️ Cloud", "💎 Gem", "🔥 Campfire",
    "🚩 Flag", "🐺 Wolf", "🏞️ Valley", "🌼 Flower", "🚂 Train"
)

private val skyFaces = faces(
    "☁️ Cloud", "🎈 Balloon", "✈️ Airplane", "🚁 Helicopter", "🐦 Bird",
    "🦅 Eagle", "☀️ Sun", "🌙 Moon", "⭐ Star", "⚡ Lightning",
    "🌧️ Rain cloud", "☔ Umbrella", "🦋 Butterfly", "🐝 Bee", "🚀 Rocket",
    "🎐 Wind chime", "🌪️ Tornado", "🦆 Duck", "❄️ Snowflake", "🐞 Ladybug"
)

private val dataFaces = faces(
    "💻 Laptop", "🖥️ Desktop", "⌨️ Keyboard", "🖱️ Mouse", "💾 Disk",
    "💿 CD", "📀 DVD", "🖨️ Printer", "📱 Smartphone", "📲 Mobile device",
    "📡 Antenna", "🔋 Battery", "🔌 Plug", "⚙️ Gear", "🤖 Robot",
    "🕹️ Joystick", "📷 Camera", "🎥 Video camera", "📟 Pager", "🧮 Abacus"
)

private val darknessFaces = faces(
    "🦇 Bat", "👻 Ghost", "🌑 New moon", "🕷️ Spider", "🕸️ Spider web",
    "🦉 Owl", "🐈‍⬛ Black cat", "🕯️ Candle", "⚰️ Coffin", "🦴 Bone",
    "💀 Skull", "🔮 Crystal ball", "🪦 Gravestone", "🪶 Feather", "🦂 Scorpion",
    "🐍 Snake", "🌫️ Fog", "🏚️ Haunted house", "🗝️ Old key", "🪰 Fly"
)

fun getCardFace(environmentId: String, pairId: Int): CardFace {
    val faces = when (environmentId) {
        Environments.DESERT.id -> desertFaces
        Environments.CANDY.id -> candyFaces
        Environments.OCEAN.id -> oceanFaces
        Environments.SPACE_PLANETS.id -> spaceFaces
        Environments.VOLCANO_FIRE.id -> volcanoFaces
        Environments.FOREST.id -> forestFaces
        Environments.FACTORIES.id -> factoryFaces
        Environments.SNOW.id -> snowFaces
        Environments.SWAMP.id -> swampFaces
        Environments.DREAMS.id -> dreamFaces
        Environments.MOUNTAINS.id -> mountainFaces
        Environments.SKY_CLOUDS.id -> skyFaces
        Environments.DATA.id -> dataFaces
        Environments.DARKNESS.id -> darknessFaces
        else -> emptyList()
    }
    val number = (pairId + 1).toString()
    return faces.getOrNull(pairId) ?: CardFace(number,number)
}

fun getCardBack(environmentId: String): String = when(environmentId){
    Environments.DESERT.id -> "🌅"
    Environments.CANDY.id -> "🎁"
    Environments.OCEAN.id -> "🌊"
    Environments.SPACE_PLANETS.id -> "🌌"
    Environments.VOLCANO_FIRE.id -> "🌋"
    Environments.FOREST.id -> "🌲"
    Environments.FACTORIES.id -> "🏭"
    Environments.SNOW.id -> "❄️"
    Environments.SWAMP.id -> "🐊"
    Environments.DREAMS.id -> "💤"
    Environments.MOUNTAINS.id -> "⛰️"
    Environments.SKY_CLOUDS.id -> "🌈"
    Environments.DATA.id -> "\uD83D\uDFE9"
    Environments.DARKNESS.id -> "\uD83C\uDF18"
    else -> "?"
}