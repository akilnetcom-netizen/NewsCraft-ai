package com.example.model

import java.util.UUID

enum class AspectRatioOption(
    val label: String,
    val ratio: Float,
    val width720: Int,
    val height720: Int,
    val width480: Int,
    val height480: Int,
    val width1080: Int,
    val height1080: Int
) {
    RATIO_16_9("16:9", 16f / 9f, 1280, 720, 854, 480, 1920, 1080),
    RATIO_9_16("9:16", 9f / 16f, 720, 1280, 480, 854, 1080, 1920),
    RATIO_1_1("1:1", 1f, 720, 720, 480, 480, 1080, 1080)
}

enum class ExportResolution(val label: String, val badge: String, val fps: Int, val bitrate: Int) {
    FAST_480P("480p Turbo", "Fastest • 1-2GB RAM", 24, 2_000_000),
    HD_720P("720p HD", "Fast • Balanced", 24, 3_800_000),
    FULL_1080P("1080p Full HD", "Broadcast 30fps", 30, 7_500_000)
}

enum class ClipType {
    PHOTO,
    VIDEO,
    ANIMATED_SCENE
}

enum class FitMode(val label: String) {
    AUTO_FIT("Smart Fit"),
    BLUR_FIT("Blur BG"),
    CROP_FILL("Fill Crop")
}

/**
 * 10 automatic photo motion animations designed to keep news viewers engaged.
 */
enum class PhotoMotionPreset(val label: String, val shortTag: String) {
    ZOOM_IN("Zoom In", "Zoom+"),
    ZOOM_OUT("Zoom Out", "Zoom-"),
    PAN_LEFT("Pan Left", "Pan L"),
    PAN_RIGHT("Pan Right", "Pan R"),
    DIAG_SWEEP("Ken Burns Sweep", "Sweep"),
    FLASH_PULSE("Flash + Zoom", "Flash"),
    HEARTBEAT("Urgent Pulse", "Pulse"),
    TILT_DRIFT("Editorial Tilt", "Tilt"),
    POP_PUNCH("Punch Focus", "Punch"),
    STATIC("Still Frame", "Still")
}

/**
 * 10 automatic newsroom transitions between clips.
 */
enum class NewsTransition(val label: String, val durationMs: Long) {
    CROSSFADE("Crossfade", 450L),
    FLASH_WHITE("News Flash", 320L),
    SLIDE_LEFT("Slide Left", 420L),
    SLIDE_RIGHT("Slide Right", 420L),
    WIPE_BAR("Accent Wipe", 480L),
    ZOOM_CUT("Zoom Cut", 360L),
    SHUTTER_BLIND("Shutter", 440L),
    GLITCH_SCAN("Signal Cut", 300L),
    DIP_BLACK("Dip Black", 500L),
    HARD_CUT("Hard Cut", 0L)
}

enum class NewsFilter(val label: String) {
    NONE("Original"),
    BROADCAST_CRISP("Broadcast"),
    CINEMA_DRAMA("Drama"),
    COOL_TECH("Tech Blue"),
    WARM_ARCHIVE("Archive"),
    NOIR_DOC("Noir Doc")
}

enum class LowerThirdStyle(val label: String) {
    BREAKING_BAR("Breaking Deck"),
    MINIMAL_GLASS("Glass Slate"),
    BOLD_BANNER("Bold Banner"),
    TICKER_ONLY("Clean Ticker"),
    DUAL_DECK("Dual Broadcast"),
    DOCUMENTARY_SLATE("Doc Slate")
}

enum class LogoPosition(val label: String, val xNorm: Float, val yNorm: Float) {
    TOP_RIGHT("Top Right", 0.86f, 0.10f),
    TOP_LEFT("Top Left", 0.14f, 0.10f),
    BOTTOM_RIGHT("Bottom Right", 0.86f, 0.74f),
    BOTTOM_LEFT("Bottom Left", 0.14f, 0.74f)
}

enum class OverlayStyle(val label: String) {
    RED_PILL("Breaking Pill"),
    DARK_BOX("Studio Box"),
    CLEAN_SHADOW("Clean White"),
    AMBER_TAG("Alert Tag")
}

enum class SubtitleLineMode(val label: String) {
    ALL("All"),
    MONOLINE("Monoline"),
    MULTILINE("Multiline")
}

enum class SubtitlePresetStyle(
    val label: String,
    val isMultilinePreferred: Boolean,
    val defaultTextArgb: Long,
    val defaultHighlightArgb: Long,
    val defaultStrokeArgb: Long
) {
    HIGHLIGHTER_PEN("Highlighter Pen", true, 0xFFFFFFFFL, 0xFFB81D9EL, 0xFF0A0D14L),
    RANDOM_SCALE("Random Scale", true, 0xFFFFFFFFL, 0xFFE11D48L, 0xFF0A0D14L),
    CHAT_BUBBLES("Chat Bubbles", false, 0xFFFFFFFFL, 0xFF7C3AEDL, 0xFF0A0D14L),
    GHOSTED("Ghosted", false, 0xFFFFFFFFL, 0xFF0F131AL, 0xFF0A0D14L),
    CLASSIC_REVEAL("Classic Reveal", true, 0xFFFACC15L, 0xFF000000L, 0xFF000000L),
    QUIET_HEADLINE("Quiet Headline", false, 0xFFFFFFFFL, 0xFF141820L, 0xFF000000L),
    HEAVY("Heavy", false, 0xFFFACC15L, 0xFF000000L, 0xFF05070BL),
    MINIMAL("Minimal", false, 0xFFFFFFFFL, 0xFF000000L, 0xFF05070BL),
    DOC_WORD_BOX("Doc Word Box", false, 0xFFFFFFFFL, 0xFFFACC15L, 0xFF0A0D14L)
}

enum class SubtitleFontOption(val label: String) {
    HIND_SILIGURI("Bangla Bold"),
    BARLOW_CONDENSED("News Condensed"),
    PLUS_JAKARTA("Clean Sans"),
    JETBRAINS_MONO("Broadcast Mono")
}

enum class SubtitleAnimation(val label: String) {
    NONE("Static"),
    POP_IN("Pop In"),
    WORD_HIGHLIGHT("Word Pulse"),
    TYPEWRITER("Typewriter"),
    SLIDE_UP("Slide Up"),
    FADE("Smooth Fade")
}

data class SubtitleCue(
    val id: String = UUID.randomUUID().toString(),
    val index: Int = 1,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

data class SubtitleStyleConfig(
    val enabled: Boolean = true,
    val fileName: String = "",
    val preset: SubtitlePresetStyle = SubtitlePresetStyle.HIGHLIGHTER_PEN,
    val lineMode: SubtitleLineMode = SubtitleLineMode.MULTILINE,
    val font: SubtitleFontOption = SubtitleFontOption.HIND_SILIGURI,
    val animation: SubtitleAnimation = SubtitleAnimation.POP_IN,
    val textColorArgb: Long = 0xFFFFFFFFL,
    val highlightColorArgb: Long = 0xFFB81D9EL,
    val strokeColorArgb: Long = 0xFF0A0D14L,
    val fontSizeScale: Float = 1.0f,
    val yNorm: Float = 0.67f,
    val cues: List<SubtitleCue> = emptyList()
)

enum class StickerCategory(val label: String) {
    ALL("All"),
    SOCIAL_BRANDS("Social & Brands"),
    BACKGROUNDS("Scene BGs"),
    MILITARY_BORDER("Border & Force"),
    WAR_FIGHT("War & Crash"),
    HEALTH_RESCUE("Rescue & Aid"),
    FAMILY_LIFE("Family & Grief"),
    GOV_CARD("Gov & Card"),
    ENERGY_INDUSTRY("Power & Gas"),
    BUSINESS_CORP("Business & Trade"),
    TECH_MONEY("Market & Tech"),
    CITY_ROAD("City & Infra"),
    WATER_SKY("Water & Sky"),
    HOUSE_NATURE("Hills & Nature"),
    RIVER_BOAT("River & Sea"),
    AIR_SKY("Air & Space"),
    PEOPLE_NEWS("People & Press"),
    CRIME_CONFLICT("Crime & Brawl"),
    ISLAMIC_CULTURE("Islamic & Faith"),
    FORCES_DEFENSE("Army & Navy"),
    DOODLE_VFX("Arrows & VFX"),
    CARTOON_SPOOKY("Comic & Spooky"),
    TIME_EVENT("Time & Events"),
    ANIMALS("Animals"),
    SPORTS_EDU("Sports & Edu"),
    ALERT_SOCIAL("Alert & UI")
}

enum class StickerMotion(val label: String) {
    FLOAT("Float"),
    BOUNCE("Bounce"),
    PULSE("Pulse"),
    FLY_ACROSS("Fly Across"),
    SHAKE("Urgent Shake")
}

enum class MotionCardStyle(val label: String) {
    NONE("Classic Sticker"),
    GLASS_PHOTO_CARD("Photo Card"),
    EDITORIAL_FRAME("Editorial Frame"),
    TACTICAL_HUD_CARD("Tactical HUD"),
    SPLIT_SPOTLIGHT_CARD("Spotlight Card")
}

enum class AnimatedStickerKind(
    val title: String,
    val bnTitle: String,
    val category: StickerCategory,
    val defaultMotion: StickerMotion,
    val keywords: List<String>
) {
    // War, Clash, Accident, Injured, Killed
    EXPLOSION("Explosion Blast", "বিস্ফোরণ", StickerCategory.WAR_FIGHT, StickerMotion.SHAKE, listOf("blast", "explosion", "bomb", "বিস্ফোরণ", "বোমা", "হামলা", "আক্রমণ", "attack")),
    FIGHT_CLASH("Fight Clash", "সংঘর্ষ / লড়াই", StickerCategory.WAR_FIGHT, StickerMotion.SHAKE, listOf("fight", "clash", "war", "combat", "যুদ্ধ", "লড়াই", "সংঘর্ষ", "মারামারি", "সংঘাত", "ধস্তাধস্তি", "দাঙ্গা")),
    ACCIDENT_CRASH("Accident / Crash", "দুর্ঘটনা / এক্সিডেন্ট", StickerCategory.WAR_FIGHT, StickerMotion.SHAKE, listOf("accident", "crash", "collision", "wreck", "দুর্ঘটনা", "এক্সিডেন্ট", "অ্যাক্সিডেন্ট", "চাপা", "উল্টে", "ধাক্কা")),
    INJURED_MEDICAL("Injured / Wound", "আহত / চিকিৎসা", StickerCategory.WAR_FIGHT, StickerMotion.PULSE, listOf("injured", "wound", "hurt", "trauma", "আহত", "জখম", "দগ্ধ", "অসুস্থ", "জরুরি বিভাগ", "রক্তাক্ত")),
    CASUALTY_TRIBUTE("Killed / Mourning", "নিহত / শোক", StickerCategory.WAR_FIGHT, StickerMotion.FLOAT, listOf("killed", "dead", "death", "casualty", "martyr", "নিহত", "মৃত্যু", "মারা", "লাশ", "মরদেহ", "শোক", "প্রাণহানি", "শহীদ")),
    AMBULANCE_RESCUE("Ambulance Rescue", "অ্যাম্বুলেন্স / উদ্ধার", StickerCategory.WAR_FIGHT, StickerMotion.FLY_ACROSS, listOf("ambulance", "rescue", "paramedic", "অ্যাম্বুলেন্স", "উদ্ধার", "ফায়ার সার্ভিস")),
    RIOT_PROTEST("Protest / Rally", "বিক্ষোভ / ধর্মঘট", StickerCategory.WAR_FIGHT, StickerMotion.SHAKE, listOf("protest", "strike", "hartal", "boycott", "বিক্ষোভ", "ধর্মঘট", "অবরোধ", "হরতাল", "প্রতিবাদ")),
    TARGET_SCOPE("Crosshair Target", "গুলি / টার্গেট", StickerCategory.WAR_FIGHT, StickerMotion.PULSE, listOf("gun", "bullet", "shoot", "sniper", "target", "গুলি", "বন্দুক", "টার্গেট", "সেনা", "army", "military", "বিজিবি")),
    MISSILE_ROCKET("Missile Strike", "ক্ষেপণাস্ত্র", StickerCategory.WAR_FIGHT, StickerMotion.FLY_ACROSS, listOf("missile", "rocket", "strike", "ক্ষেপণাস্ত্র", "রকেট", "মিসাইল", "ড্রোন", "drone")),
    FIRE_FLAME("Raging Fire", "আগুন / অগ্নিকাণ্ড", StickerCategory.WAR_FIGHT, StickerMotion.PULSE, listOf("fire", "flame", "burn", "আগুন", "অগ্নিকাণ্ড", "দাবানল", "পুড়ে", "ভস্মীভূত")),
    SHIELD_DEFENSE("Police & Defense", "পুলিশ / নিরাপত্তা", StickerCategory.WAR_FIGHT, StickerMotion.BOUNCE, listOf("defense", "security", "police", "shield", "পুলিশ", "নিরাপত্তা", "প্রতিরক্ষা", "র‍্যাব", "আইনশৃঙ্খলা", "গ্রেপ্তার", "আটক")),
    EARTHQUAKE("Earthquake Tremor", "ভূমিকম্প", StickerCategory.WAR_FIGHT, StickerMotion.SHAKE, listOf("earthquake", "tremor", "quake", "ভূমিকম্প", "কম্পন", "ধস")),

    // Government, Parliament, Cards, Law
    GOVERNMENT_PARLIAMENT("Government / Parliament", "সরকার / সংসদ", StickerCategory.GOV_CARD, StickerMotion.PULSE, listOf("government", "parliament", "ministry", "minister", "cabinet", "সরকার", "সরকারি", "সংসদ", "মন্ত্রণালয়", "মন্ত্রী", "প্রধানমন্ত্রী", "উপদেষ্টা", "প্রজ্ঞাপন")),
    ID_CARD_PASSPORT("NID / Smart Card", "কার্ড / এনআইডি", StickerCategory.GOV_CARD, StickerMotion.BOUNCE, listOf("card", "nid", "passport", "smartcard", "visa", "ration", "atm", "কার্ড", "স্মার্টকার্ড", "এনআইডি", "ভাতা", "রেশন", "পাসপোর্ট", "ভিসা", "আইডি")),
    VOTE_ELECTION("Election / Vote", "নির্বাচন / ভোট", StickerCategory.GOV_CARD, StickerMotion.BOUNCE, listOf("vote", "election", "ballot", "poll", "ভোট", "নির্বাচন", "ব্যালট", "প্রার্থী", "কেন্দ্র")),
    COURT_JUSTICE("Court & Law", "আদালত / আইন", StickerCategory.GOV_CARD, StickerMotion.PULSE, listOf("court", "law", "judge", "verdict", "case", "আদালত", "আইন", "মামলা", "বিচার", "হাইকোর্ট", "রায়", "জামিন")),
    DOCUMENT_GAZETTE("Official Notice / Order", "নোটিশ / প্রজ্ঞাপন", StickerCategory.GOV_CARD, StickerMotion.FLOAT, listOf("notice", "order", "document", "report", "নোটিশ", "আদেশ", "তালিকা", "নথি", "বাজেট", "চুক্তিপত্র")),

    // Power, Electricity, Gas, Fuel, Industry
    ELECTRIC_POWER("Electricity / Power", "বিদ্যুৎ / লোডশেডিং", StickerCategory.ENERGY_INDUSTRY, StickerMotion.SHAKE, listOf("electric", "electricity", "power", "grid", "outage", "বিদ্যুৎ", "বিদ্যুত", "লোডশেডিং", "গ্রিড", "ট্রান্সফরমার", "সাবস্টেশন", "মিটার")),
    GAS_CYLINDER("Gas / Cylinder / Fuel", "গ্যাস / জ্বালানি", StickerCategory.ENERGY_INDUSTRY, StickerMotion.PULSE, listOf("gas", "lpg", "cylinder", "fuel", "oil", "petrol", "diesel", "গ্যাস", "সিলিন্ডার", "জ্বালানি", "তেল", "ডিজেল", "পেট্রোল", "পাইপলাইন")),
    FACTORY_INDUSTRY("Factory / Garments", "কারখানা / শিল্প", StickerCategory.ENERGY_INDUSTRY, StickerMotion.FLOAT, listOf("factory", "garments", "industry", "export", "worker", "কারখানা", "গার্মেন্টস", "শিল্প", "রপ্তানি", "পোশাক", "মিল")),
    SOLAR_ENERGY("Solar / Renewable", "সৌরবিদ্যুৎ / শক্তি", StickerCategory.ENERGY_INDUSTRY, StickerMotion.PULSE, listOf("solar", "renewable", "energy", "সৌর", "নবায়নযোগ্য", "শক্তি")),

    // Market, Goods, Charts, Money, Tech
    GOODS_MARKET("Goods / Commodities", "পণ্য / নিত্যপণ্য", StickerCategory.TECH_MONEY, StickerMotion.BOUNCE, listOf("goods", "product", "grocery", "rice", "onion", "commodity", "পণ্য", "দ্রব্য", "দ্রব্যমূল্য", "নিত্যপণ্য", "চাল", "ডাল", "পেঁয়াজ", "সবজি", "মালামাল")),
    CHART_UP("Rising Chart", "ঊর্ধ্বমুখী চার্ট", StickerCategory.TECH_MONEY, StickerMotion.BOUNCE, listOf("chart", "market", "economy", "price", "stock", "growth", "rise", "চার্ট", "বাজার", "দাম", "অর্থনীতি", "শেয়ার", "ব্যবসা", "প্রবৃদ্ধি", "রেকর্ড")),
    PRICE_DROP_CHART("Falling Chart / Loss", "দরপতন / ক্ষতি চার্ট", StickerCategory.TECH_MONEY, StickerMotion.SHAKE, listOf("loss", "drop", "fall", "crash", "deficit", "কমেছে", "দরপতন", "ক্ষতি", "লোকসান", "হ্রাস", "ঘাটতি")),
    PIE_STATS_CHART("Survey / Data Stats", "জরিপ / পরিসংখ্যান", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("survey", "data", "percent", "stats", "statistics", "জরিপ", "পরিসংখ্যান", "শতাংশ", "গবেষণা", "রিপোর্ট")),
    INFLATION_TAG("Price Hike Tag", "মূল্যবৃদ্ধি / ট্যাক্স", StickerCategory.TECH_MONEY, StickerMotion.BOUNCE, listOf("tax", "vat", "inflation", "cost", "fee", "মূল্যবৃদ্ধি", "ভ্যাট", "কর", "ট্যাক্স", "ভাড়া", "বেড়েছে")),
    MONEY_COIN("Taka / Bank / Finance", "টাকা / ব্যাংক", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("money", "bank", "taka", "dollar", "loan", "remittance", "টাকা", "ব্যাংক", "কোটি", "অর্থ", "ডলার", "ঋণ", "রেমিট্যান্স")),
    TECH_CHIP("AI & Tech", "প্রযুক্তি / মোবাইল", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("tech", "ai", "digital", "phone", "internet", "প্রযুক্তি", "ডিজিটাল", "মোবাইল", "ইন্টারনেট", "কম্পিউটার", "অ্যাপ")),
    CYBER_HACK("Cyber / Scam Alert", "সাইবার / প্রতারণা", StickerCategory.TECH_MONEY, StickerMotion.SHAKE, listOf("cyber", "hack", "scam", "fraud", "hacking", "সাইবার", "হ্যাক", "হ্যাকিং", "প্রতারণা", "জালিয়াতি")),

    // Islamic & Culture
    MOSQUE_ISLAMIC("Mosque / Islamic", "ইসলামিক / মসজিদ", StickerCategory.ISLAMIC_CULTURE, StickerMotion.FLOAT, listOf("islamic", "islam", "mosque", "masjid", "namaz", "waz", "muslim", "ইসলাম", "ইসলামিক", "ইসলামী", "মসজিদ", "নামাজ", "জুম্মা", "ওয়াজ", "মাদ্রাসা", "ধর্ম")),
    CRESCENT_RAMADAN("Crescent / Eid / Hajj", "চাঁদ / ঈদ / রমজান", StickerCategory.ISLAMIC_CULTURE, StickerMotion.PULSE, listOf("eid", "ramadan", "hajj", "moon", "crescent", "iftar", "ঈদ", "রমজান", "রোজা", "ইফতার", "হজ্ব", "হজ", "চাঁদ", "কুরবানি")),

    // Air & Sky
    AIRPLANE("Jet Airplane", "বিমান / প্লেন", StickerCategory.AIR_SKY, StickerMotion.FLY_ACROSS, listOf("plane", "airplane", "flight", "airport", "jet", "বিমান", "প্লেন", "ফ্লাইট", "বিমানবন্দর", "শাহজালাল", "আকাশ")),
    HELICOPTER("Chopper Helicopter", "হেলিকপ্টার", StickerCategory.AIR_SKY, StickerMotion.FLOAT, listOf("helicopter", "chopper", "হেলিকপ্টার")),
    SATELLITE("News Satellite", "স্যাটেলাইট", StickerCategory.AIR_SKY, StickerMotion.FLOAT, listOf("satellite", "signal", "broadcast", "স্যাটেলাইট", "সংযোগ", "নেটওয়ার্ক")),

    // River & Boat
    RIVER_LAUNCH("River Launch", "লঞ্চ / ফেরি", StickerCategory.RIVER_BOAT, StickerMotion.FLOAT, listOf("launch", "ferry", "ship", "steamer", "port", "লঞ্চ", "ফেরি", "জাহাজ", "টার্মিনাল", "সদরঘাট", "বন্দর")),
    WOODEN_BOAT("River Boat", "নৌকা", StickerCategory.RIVER_BOAT, StickerMotion.FLOAT, listOf("boat", "fishing", "নৌকা", "ট্রলার", "মাঝি")),
    RIVER_WAVES("River / Flood", "নদী / বন্যা", StickerCategory.RIVER_BOAT, StickerMotion.FLOAT, listOf("river", "flood", "water", "sea", "padma", "meghna", "jamuna", "নদী", "বন্যা", "পানি", "পদ্মা", "মেঘনা", "যমুনা", "সাগর")),

    // City & Road
    CITY_SKYLINE("City Skyline", "শহর / ঢাকা", StickerCategory.CITY_ROAD, StickerMotion.PULSE, listOf("city", "dhaka", "urban", "capital", "metro", "শহর", "ঢাকা", "রাজধানী", "নগর", "চট্টগ্রাম", "সিলেট")),
    SPEED_CAR("Car / Private Vehicle", "গাড়ি", StickerCategory.CITY_ROAD, StickerMotion.FLY_ACROSS, listOf("car", "auto", "vehicle", "truck", "গাড়ি", "প্রাইভেটকার", "ট্রাক", "মোটরসাইকেল", "যানবাহন")),
    CITY_BUS("City Bus", "বাস", StickerCategory.CITY_ROAD, StickerMotion.FLY_ACROSS, listOf("bus", "transport", "বাস", "পরিবহন", "যাত্রী")),
    METRO_TRAIN("Metro / Train", "রেল / মেট্রোরেল", StickerCategory.CITY_ROAD, StickerMotion.FLY_ACROSS, listOf("train", "metro", "rail", "স্টেশন", "ট্রেন", "রেল", "মেট্রোরেল")),
    HIGHWAY_ROAD("Highway Road", "রাস্তা / সড়ক", StickerCategory.CITY_ROAD, StickerMotion.FLOAT, listOf("road", "street", "highway", "traffic", "রাস্তা", "সড়ক", "মহাসড়ক", "যানজট", "ফুটপাত")),
    BRIDGE_ARCH("Padma Bridge", "সেতু / ব্রিজ", StickerCategory.CITY_ROAD, StickerMotion.FLOAT, listOf("bridge", "flyover", "সেতু", "ব্রিজ", "ফ্লাইওভার")),

    // House & Nature
    HOUSE_HOME("Modern House", "বাড়ি / ভবন", StickerCategory.HOUSE_NATURE, StickerMotion.BOUNCE, listOf("house", "home", "building", "apartment", "বাড়ি", "ঘর", "ঘরবাড়ি", "ভবন", "বাসা", "ফ্ল্যাট")),
    VILLAGE_HUT("Village Home", "গ্রাম / ঘরবাড়ি", StickerCategory.HOUSE_NATURE, StickerMotion.FLOAT, listOf("village", "rural", "গ্রাম", "কুঁড়েঘর", "বসতি", "উপজেলা", "জেলা")),
    HOSPITAL("Hospital Care", "হাসপাতাল", StickerCategory.HOUSE_NATURE, StickerMotion.PULSE, listOf("hospital", "clinic", "patient", "doctor", "হাসপাতাল", "রোগী", "চিকিৎসা", "স্বাস্থ্য", "মেডিকেল")),
    GREEN_TREE("Green Trees", "গাছপালা / বন", StickerCategory.HOUSE_NATURE, StickerMotion.FLOAT, listOf("tree", "forest", "green", "nature", "plant", "গাছ", "গাছপালা", "বন", "প্রকৃতি", "পরিবেশ", "বাগান")),
    AGRICULTURE_CROP("Agriculture / Rice", "কৃষি / ফসল", StickerCategory.HOUSE_NATURE, StickerMotion.FLOAT, listOf("farm", "farmer", "crop", "rice", "harvest", "কৃষি", "কৃষক", "ফসল", "ধান", "চাষ", "খেত")),
    SUN_SHINE("Bright Sun / Heat", "সূর্য / তাপপ্রবাহ", StickerCategory.HOUSE_NATURE, StickerMotion.PULSE, listOf("sun", "heat", "summer", "weather", "সূর্য", "রোদ", "তাপমাত্রা", "তাপপ্রবাহ", "গ্রীষ্ম", "আবহাওয়া")),
    STORM_RAIN("Rain & Storm", "বৃষ্টি / ঝড়", StickerCategory.HOUSE_NATURE, StickerMotion.SHAKE, listOf("rain", "storm", "cyclone", "lightning", "বৃষ্টি", "ঝড়", "ঘূর্ণিঝড়", "বজ্রপাত", "কালবৈশাখী")),

    // People, Jobs & News
    JOB_CAREER("Job / Recruitment", "চাকরি / নিয়োগ", StickerCategory.PEOPLE_NEWS, StickerMotion.BOUNCE, listOf("job", "career", "vacancy", "salary", "office", "employ", "চাকরি", "চাকরী", "নিয়োগ", "বেতন", "কর্মসংস্থান", "অফিস", "বিসিএস", "আবেদন")),
    MAN_ANCHOR("Man / Reporter", "মানুষ / রিপোর্টার", StickerCategory.PEOPLE_NEWS, StickerMotion.BOUNCE, listOf("man", "person", "reporter", "anchor", "speaker", "মানুষ", "লোক", "ব্যক্তি", "রিপোর্টার", "বক্তা")),
    CROWD_PEOPLE("People Crowd", "জনতা / মিছিল", StickerCategory.PEOPLE_NEWS, StickerMotion.PULSE, listOf("crowd", "people", "public", "rally", "জনতা", "মানুষজন", "সমাবেশ", "মিছিল", "জনগণ", "নাগরিক")),
    MICROPHONE("News Mic", "বক্তব্য / সংবাদ", StickerCategory.PEOPLE_NEWS, StickerMotion.PULSE, listOf("speech", "interview", "press", "mic", "বক্তব্য", "সংবাদ", "ব্রিফিং", "সাক্ষাৎকার", "মাইক")),
    HANDSHAKE("Agreement Deal", "চুক্তি / বৈঠক", StickerCategory.PEOPLE_NEWS, StickerMotion.BOUNCE, listOf("deal", "meeting", "summit", "চুক্তি", "বৈঠক", "সম্মেলন", "আলোচনা")),
    HEART_DONATE("Relief / Aid / Help", "সাহায্য / ত্রাণ", StickerCategory.PEOPLE_NEWS, StickerMotion.PULSE, listOf("relief", "aid", "help", "donate", "ত্রাণ", "সাহায্য", "সহায়তা", "অনুদান", "মানবিক")),

    // Sports & Education
    EDUCATION_BOOK("Education / Exam", "শিক্ষা / পরীক্ষা", StickerCategory.SPORTS_EDU, StickerMotion.BOUNCE, listOf("school", "college", "university", "exam", "student", "শিক্ষা", "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "পরীক্ষা", "ফলাফল", "ছাত্র", "শিক্ষার্থী")),
    SPORTS_TROPHY("Sports / Cricket", "খেলা / ক্রিকেট", StickerCategory.SPORTS_EDU, StickerMotion.BOUNCE, listOf("cricket", "football", "match", "win", "goal", "trophy", "খেলা", "ক্রিকেট", "ফুটবল", "ম্যাচ", "গোল", "টুর্নামেন্ট", "বাংলাদেশ দল")),

    // Animals
    FLYING_BIRDS("Flying Birds", "পাখি", StickerCategory.ANIMALS, StickerMotion.FLY_ACROSS, listOf("bird", "eagle", "flock", "পাখি", "কবুতর", "বক")),
    SWIMMING_FISH("River Fish", "মাছ / ইলিশ", StickerCategory.ANIMALS, StickerMotion.FLOAT, listOf("fish", "hilsha", "মাছ", "ইলিশ", "মৎস্য")),
    WILD_ANIMAL("Tiger / Animal", "পশু / বাঘ", StickerCategory.ANIMALS, StickerMotion.BOUNCE, listOf("animal", "tiger", "lion", "wildlife", "sundarbans", "পশু", "প্রাণী", "বাঘ", "হরিণ", "সুন্দরবন", "গরু")),

    // Alert, Social & Random Keyword Kinetic Card
    BREAKING_SIREN("Breaking Siren", "জরুরি সতর্কতা", StickerCategory.ALERT_SOCIAL, StickerMotion.SHAKE, listOf("alert", "warning", "breaking", "emergency", "সতর্কতা", "জরুরি", "বিপদ", "হুঁশিয়ারি", "ব্রেকিং")),
    SUBSCRIBE_CTA("Subscribe Bell", "সাবস্ক্রাইব", StickerCategory.ALERT_SOCIAL, StickerMotion.BOUNCE, listOf("subscribe", "follow", "like", "channel", "সাবস্ক্রাইব", "শেয়ার", "ফলো", "চ্যানেল")),

    // Crime, Knife (চাকু) & Brawl (মারামারি)
    KNIFE_DAGGER("Knife / Weapon", "চাকু / ছুরি", StickerCategory.CRIME_CONFLICT, StickerMotion.SHAKE, listOf("knife", "dagger", "blade", "stab", "weapon", "চাকু", "ছুরি", "চাপাতি", "ধারালো", "কোপ", "ছিনতাই", "দেশীয় অস্ত্র")),
    PUNCH_BRAWL("Fight / Brawl", "মারামারি / হাতাহাতি", StickerCategory.CRIME_CONFLICT, StickerMotion.SHAKE, listOf("brawl", "punch", "beat", "fighting", "scuffle", "মারামারি", "হাতাহাতি", "ঘুষি", "লাঠিসোটা", "ধাওয়া", "গণপিটুনি", "ভাঙচুর")),
    HANDCUFFS_ARREST("Arrest / Handcuffs", "গ্রেপ্তার / হাতকড়া", StickerCategory.CRIME_CONFLICT, StickerMotion.PULSE, listOf("arrest", "handcuffs", "jail", "prison", "crime", "গ্রেপ্তার", "হাতকড়া", "কারাগার", "অপরাধ", "আটক", "ডাকাতি", "চুরি")),
    CCTV_CAMERA("CCTV / Surveillance", "সিসিটিভি / নজরদারি", StickerCategory.CRIME_CONFLICT, StickerMotion.FLOAT, listOf("cctv", "surveillance", "camera", "monitor", "সিসিটিভি", "নজরদারি", "ফুটেজ", "তদন্ত")),

    // Business & Corporate Trade
    BUSINESS_OFFICE("Business / Corporate", "ব্যবসা / অফিস", StickerCategory.BUSINESS_CORP, StickerMotion.BOUNCE, listOf("business", "corporate", "company", "office", "startup", "ব্যবসা", "কোম্পানি", "বাণিজ্য", "প্রতিষ্ঠান", "অফিস", "উদ্যোক্তা", "বিনিয়োগ")),
    ECOMMERCE_CART("E-Commerce / Retail", "ই-কমার্স / শপিং", StickerCategory.BUSINESS_CORP, StickerMotion.FLY_ACROSS, listOf("ecommerce", "shop", "store", "retail", "buy", "order", "ই-কমার্স", "কেনাকাটা", "অনলাইন শপ", "দোকান", "বিক্রি")),
    GLOBE_TRADE("Global Trade / Export", "বিশ্ব বাণিজ্য / রপ্তানি", StickerCategory.BUSINESS_CORP, StickerMotion.FLOAT, listOf("export", "import", "global", "trade", "world", "আমদানি", "রপ্তানি", "বিশ্ব বাণিজ্য", "আন্তর্জাতিক", "বন্দর")),
    DELIVERY_PARCEL("Delivery / Logistics", "ডেলিভারি / পার্সেল", StickerCategory.BUSINESS_CORP, StickerMotion.FLY_ACROSS, listOf("delivery", "parcel", "courier", "logistics", "cargo", "ডেলিভারি", "পার্সেল", "কুরিয়ার", "পণ্য পরিবহন")),

    // Deep Technology, AI, Cloud & Gadgets
    LAPTOP_CODE("Laptop / Software", "ল্যাপটপ / কোডিং", StickerCategory.TECH_MONEY, StickerMotion.FLOAT, listOf("laptop", "coding", "software", "computer", "developer", "ল্যাপটপ", "কম্পিউটার", "সফটওয়্যার", "কোডিং", "ওয়েবসাইট")),
    AI_ROBOT("AI & Robotics", "এআই / রোবট", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("robot", "ai", "automation", "chatbot", "machine", "এআই", "রোবট", "কৃত্রিম বুদ্ধিমত্তা", "অটোমেশন")),
    CLOUD_SERVER("Cloud & Data Server", "ক্লাউড / সার্ভার", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("cloud", "server", "database", "hosting", "data", "ক্লাউড", "সার্ভার", "ডেটা", "ইন্টারনেট")),
    DRONE_TECH("Drone / Tech Cam", "ড্রোন / টেকনোলজি", StickerCategory.TECH_MONEY, StickerMotion.FLOAT, listOf("drone", "uav", "quadcopter", "tech", "ড্রোন", "টেক", "প্রযুক্তি", "ক্যামেরা")),
    WIFI_5G("5G / WiFi Network", "৫জি / নেটওয়ার্ক", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("wifi", "5g", "telecom", "network", "broadband", "ওয়াইফাই", "৫জি", "নেটওয়ার্ক", "ব্রডব্যান্ড", "সিম")),

    // Water & Sky Dedicated Shapes
    WATER_DROP("Water / Supply", "পানি / জল", StickerCategory.WATER_SKY, StickerMotion.BOUNCE, listOf("water", "drinking", "drop", "tank", "wasa", "পানি", "জল", "পানীয়", "ওয়াসা", "নলকূপ", "ট্যাংকার")),
    FLOOD_SUBMERGE("Flood / Waterlogging", "বন্যা / জলাবদ্ধতা", StickerCategory.WATER_SKY, StickerMotion.SHAKE, listOf("flood", "submerge", "waterlogging", "deluge", "বন্যা", "জলাবদ্ধতা", "প্লাবন", "ডুবে", "তলিয়ে", "নদীভাঙন")),
    DAM_WATERFALL("Dam / Waterfall", "বাঁধ / জলপ্রপাত", StickerCategory.WATER_SKY, StickerMotion.FLOAT, listOf("dam", "waterfall", "hydro", "cascade", "বাঁধ", "স্লুইসগেট", "ঝরনা", "জলপ্রপাত", "খাল")),
    SKY_CLOUDS("Sky & Clouds", "আকাশ / মেঘ", StickerCategory.WATER_SKY, StickerMotion.FLOAT, listOf("sky", "cloud", "atmosphere", "breeze", "আকাশ", "মেঘ", "মেঘলা", "বাতাস", "নীল আকাশ")),
    MOON_STARS("Night Sky / Moon", "রাতের আকাশ / চাঁদ-তারা", StickerCategory.WATER_SKY, StickerMotion.FLOAT, listOf("night", "stars", "moonlight", "cosmos", "রাত", "রাতের আকাশ", "চাঁদ", "তারা", "নক্ষত্র")),
    RAINBOW_SKY("Rainbow / Clear Sky", "রংধনু / স্বচ্ছ আকাশ", StickerCategory.WATER_SKY, StickerMotion.PULSE, listOf("rainbow", "horizon", "sunrise", "sunset", "রংধনু", "রৌদ্রোজ্জ্বল", "সূর্যোদয়", "সূর্যাস্ত")),
    ROCKET_SPACE("Space / Rocket", "মহাকাশ / রকেট", StickerCategory.AIR_SKY, StickerMotion.FLY_ACROSS, listOf("rocket", "space", "launch", "orbit", "nasa", "মহাকাশ", "রকেট", "কক্ষপথ", "উৎক্ষেপণ")),

    // Diverse People (মানুষ) & Professions
    WOMAN_PERSON("Woman / Citizen", "নারী / মহিলা", StickerCategory.PEOPLE_NEWS, StickerMotion.BOUNCE, listOf("woman", "female", "lady", "mother", "girl", "নারী", "মহিলা", "মা", "মেয়ে", "ছাত্রী", "কর্মজীবী নারী")),
    FAMILY_GROUP("Family / Parents", "পরিবার / মা-বাবা-শিশু", StickerCategory.FAMILY_LIFE, StickerMotion.FLOAT, listOf("family", "child", "parents", "kids", "মানুষ", "পরিবার", "শিশু", "সন্তান", "মা-বাবা", "স্বজন")),
    WORKER_HELMET("Worker / Labor", "শ্রমিক / কর্মী", StickerCategory.PEOPLE_NEWS, StickerMotion.BOUNCE, listOf("worker", "labor", "engineer", "mason", "শ্রমিক", "মজুর", "নির্মাণকর্মী", "কারিগর", "ইঞ্জিনিয়ার")),
    DOCTOR_NURSE("Doctor / Medical Staff", "ডাক্তার / নার্স", StickerCategory.HEALTH_RESCUE, StickerMotion.PULSE, listOf("doctor", "nurse", "surgeon", "physician", "ডাক্তার", "চিকিৎসক", "নার্স", "স্বাস্থ্যকর্মী")),
    STUDENT_YOUTH("Student / Youth", "ছাত্র / তরুণ", StickerCategory.SPORTS_EDU, StickerMotion.BOUNCE, listOf("student", "youth", "graduate", "teen", "ছাত্র", "শিক্ষার্থী", "তরুণ", "যুবক", "ক্যাম্পাস")),

    // Medicine, Food, Camera & Audio Media
    MEDICINE_PILL("Medicine / Pharmacy", "ওষুধ / চিকিৎসা", StickerCategory.HEALTH_RESCUE, StickerMotion.PULSE, listOf("medicine", "pill", "tablet", "pharmacy", "vaccine", "ওষুধ", "ট্যাবলেট", "ফার্মেসি", "ভ্যাকসিন", "টিকা")),
    FOOD_PLATE("Food / Kitchen / Meal", "খাবার / খাদ্য", StickerCategory.TECH_MONEY, StickerMotion.BOUNCE, listOf("food", "meal", "rice", "restaurant", "kitchen", "খাবার", "খাদ্য", "ভাত", "বিরিয়ানি", "হোটেল", "রেস্তোরাঁ")),
    CAMERA_MEDIA("Camera / Photojournalism", "ক্যামেরা / মিডিয়া", StickerCategory.PEOPLE_NEWS, StickerMotion.PULSE, listOf("camera", "photo", "media", "video", "studio", "ক্যামেরা", "ছবি", "ভিডিও", "মিডিয়া", "সাংবাদিকতা")),
    MUSIC_AUDIO("Audio / Voice / Sound", "অডিও / ভয়েস", StickerCategory.ALERT_SOCIAL, StickerMotion.PULSE, listOf("audio", "voice", "music", "sound", "podcast", "অডিও", "ভয়েস", "মিউজিক", "গান", "শব্দ", "কণ্ঠ")),

    // Arrows, Doodles, Censored, Reactions, Symbols, Countdown, Celebration, Glitch, Light
    ARROW_POINTER("Arrow / Pointer", "তীর / নির্দেশক", StickerCategory.DOODLE_VFX, StickerMotion.BOUNCE, listOf("arrow", "pointer", "direction", "next", "তীর", "নির্দেশ", "অ্যারো")),
    DOODLE_SCRIBBLE("Doodle / Scribble", "ডুডল / স্কেচ", StickerCategory.DOODLE_VFX, StickerMotion.FLOAT, listOf("doodle", "sketch", "scribble", "underline", "ডুডল", "দাগ", "হাইলাইট")),
    CENSORED_BAR("Censored / Redact", "সেন্সরড / গোপন", StickerCategory.DOODLE_VFX, StickerMotion.SHAKE, listOf("censored", "redact", "blur", "secret", "সেন্সরড", "গোপন", "ব্লার")),
    REACTION_EMOJI("Reaction Emoji", "রিয়্যাকশন / ইমোজি", StickerCategory.CARTOON_SPOOKY, StickerMotion.BOUNCE, listOf("reaction", "emoji", "shock", "wow", "angry", "রিয়্যাকশন", "ইমোজি", "অবাক")),
    SYMBOL_BADGE("Symbol / Icon", "সিম্বল / প্রতীক", StickerCategory.DOODLE_VFX, StickerMotion.PULSE, listOf("symbol", "sign", "icon", "mark", "সিম্বল", "প্রতীক", "চিহ্ন")),
    COUNTDOWN_TIMER("Countdown 3-2-1", "কাউন্টডাউন / টাইমার", StickerCategory.TIME_EVENT, StickerMotion.PULSE, listOf("countdown", "timer", "321", "কাউন্টডাউন", "অপেক্ষা")),
    CELEBRATION_CONFETTI("Celebration / Party", "উদযাপন / সেলিব্রেশন", StickerCategory.TIME_EVENT, StickerMotion.BOUNCE, listOf("celebration", "confetti", "party", "win", "সেলিব্রেশন", "উদযাপন", "আনন্দ", "উৎসব")),
    GLITCH_VFX("Glitch / Signal VFX", "গ্লিচ / সিগন্যাল", StickerCategory.DOODLE_VFX, StickerMotion.SHAKE, listOf("glitch", "vhs", "static", "error", "গ্লিচ", "সিগন্যাল", "ঝিরঝির")),
    LIGHT_FLARE("Light / Idea Glow", "লাইট / আলোকরশ্মি", StickerCategory.DOODLE_VFX, StickerMotion.PULSE, listOf("light", "bulb", "glow", "flare", "spotlight", "লাইট", "আলো", "বাল্ব")),
    WEIRD_SOUND_SFX("Weird Sound / SFX", "অদ্ভুত শব্দ / সাউন্ড", StickerCategory.CARTOON_SPOOKY, StickerMotion.SHAKE, listOf("weird sound", "sfx", "sound effect", "noise", "অদ্ভুত শব্দ", "অদ্ভুত", "শব্দ", "সাউন্ড")),

    // Comic, Cartoon, Ghost/Spooky, Nursing, Energy
    COMIC_POP_TEXT("Comic Pop Burst", "কমিক বাবল / বুম", StickerCategory.CARTOON_SPOOKY, StickerMotion.BOUNCE, listOf("comic", "boom", "pow", "bang", "কমিক", "কার্টুন বাবল")),
    GHOST_SPOOKY("Ghost / Spooky", "ভূত / রহস্যময়", StickerCategory.CARTOON_SPOOKY, StickerMotion.FLOAT, listOf("ghost", "spooky", "haunted", "horror", "ভূত", "ভুত", "ভৌতিক", "অলৌকিক", "রহস্য")),
    CARTOON_HERO("Cartoon Character", "কার্টুন চরিত্র", StickerCategory.CARTOON_SPOOKY, StickerMotion.BOUNCE, listOf("cartoon", "toon", "animation", "কার্টুন", "অ্যানিমেশন")),
    NURSING_CAP("Nursing / Healthcare", "নার্সিং / সেবা", StickerCategory.HEALTH_RESCUE, StickerMotion.PULSE, listOf("nursing", "nurse", "care", "injection", "নার্সিং", "নার্স", "সেবা")),
    ENERGY_BATTERY("Energy / Power Boost", "এনার্জি / শক্তি", StickerCategory.ENERGY_INDUSTRY, StickerMotion.PULSE, listOf("energy", "battery", "boost", "charge", "এনার্জি", "ব্যাটারি", "শক্তি")),

    // Islamic Huzur, Crime Thief/Terror/Extortion, Presenter, Army/Navy/Drone Strike, Charity, Announce, Encroach, Time/ML
    HUZUR_SCHOLAR("Islamic Scholar / Huzur", "হুজুর / আলেম", StickerCategory.ISLAMIC_CULTURE, StickerMotion.FLOAT, listOf("huzur", "imam", "maulana", "scholar", "হুজুর", "আলেম", "মাওলানা", "ইমাম", "বক্তা")),
    THIEF_MASKED("Thief / Robber", "চোর / ডাকাত", StickerCategory.CRIME_CONFLICT, StickerMotion.SHAKE, listOf("thief", "robber", "burglar", "mask", "চোর", "ডাকাত", "চুরি", "ডাকাতি")),
    TERROR_DANGER("Terror / Extortion / Tender", "সন্ত্রাসী / চাঁদাবাজি / টেন্ডারবাজি", StickerCategory.CRIME_CONFLICT, StickerMotion.SHAKE, listOf("terrorist", "extortion", "tender", "mafia", "সন্ত্রাসী", "সন্ত্রাস", "চাঁদাবাজি", "টেন্ডারবাজি", "দখলদার")),
    NEWS_PRESENTER("News Presenter / Anchor", "নিউজ প্রেজেন্টার / উপস্থাপক", StickerCategory.PEOPLE_NEWS, StickerMotion.PULSE, listOf("presenter", "news anchor", "host", "নিউজ প্রেজেন্টার", "উপস্থাপক", "সংবাদ পাঠক")),
    ARMY_TANK("Army / Land Force", "সেনাবাহিনী / ট্যাংক", StickerCategory.FORCES_DEFENSE, StickerMotion.FLY_ACROSS, listOf("army", "tank", "troops", "military", "সেনাবাহিনী", "সেনা", "ট্যাংক", "সৈন্য")),
    NAVY_WARSHIP("Navy / Warship", "নৌবাহিনী / যুদ্ধজাহাজ", StickerCategory.FORCES_DEFENSE, StickerMotion.FLOAT, listOf("navy", "warship", "submarine", "নৌবাহিনী", "নৌসেনা", "যুদ্ধজাহাজ", "সাবমেরিন")),
    DRONE_STRIKE("Drone Strike / Attack", "ড্রোন হামলা / স্ট্রাইক", StickerCategory.FORCES_DEFENSE, StickerMotion.SHAKE, listOf("drone strike", "drone attack", "uav strike", "ড্রোন হামলা", "ড্রোন আক্রমণ")),
    CHARITY_DONATE("Charity / Donation Drive", "দান কর্মসূচি / সহায়তা", StickerCategory.PEOPLE_NEWS, StickerMotion.BOUNCE, listOf("charity", "donate", "donation", "দান", "দান কর্মসূচি", "যাকাত", "সাদকা")),
    ANNOUNCEMENT_HORN("Official Announcement", "ঘোষণা / মাইকিং", StickerCategory.GOV_CARD, StickerMotion.PULSE, listOf("announcement", "declare", "notice", "ঘোষণা", "মাইকিং", "বিজ্ঞপ্তি")),
    OCCUPATION_FLAG("Occupation / Eviction", "দখল / উচ্ছেদ", StickerCategory.CITY_ROAD, StickerMotion.SHAKE, listOf("occupy", "grab", "eviction", "bulldozer", "দখল", "অবৈধ দখল", "উচ্ছেদ")),
    CALENDAR_YEAR("Day / Month / Year", "দিন / মাস / বছর", StickerCategory.TIME_EVENT, StickerMotion.BOUNCE, listOf("day", "month", "year", "calendar", "anniversary", "দিন", "মাস", "বছর", "তারিখ", "ক্যালেন্ডার")),
    TIME_MACHINE("Time Machine / Clock", "টাইম মেশিন / সময়", StickerCategory.TIME_EVENT, StickerMotion.PULSE, listOf("time machine", "clock", "portal", "history", "টাইম মেশিন", "সময়", "ঘড়ি", "অতীত", "ভবিষ্যৎ")),
    ML_NEURAL_NET("Machine Learning / AI", "মেশিন লার্নিং / নেটওয়ার্ক", StickerCategory.TECH_MONEY, StickerMotion.PULSE, listOf("machine learning", "neural", "deep learning", "মেশিন লার্নিং", "লার্নিং", "নিউরাল")),

    // Auto Documentary Storytelling Visuals (10 new primitives)
    MAP_PIN_ROUTE("Border Route Map", "সীমান্ত ম্যাপ ও রুট", StickerCategory.MILITARY_BORDER, StickerMotion.PULSE, listOf("map", "route", "border", "location", "territory", "gps", "ম্যাপ", "মানচিত্র", "সীমান্ত", "এলাকা", "অঞ্চল", "রুট", "বান্দরবান", "রুমা")),
    HOURGLASS_SAND("Time Elapsed Hourglass", "সময় গণনা / বালিঘড়ি", StickerCategory.TIME_EVENT, StickerMotion.FLOAT, listOf("hourglass", "waiting", "delay", "pending", "deadline", "duration", "বালিঘড়ি", "অপেক্ষা", "দীর্ঘ সময়", "বিলম্ব", "এখনো", "শুরু হয়")),
    JUSTICE_SCALE("Justice & Truth Scale", "ন্যায়বিচার / তদন্ত", StickerCategory.GOV_CARD, StickerMotion.FLOAT, listOf("justice", "scale", "truth", "probe", "inquiry", "verdict", "বিচার", "ন্যায়বিচার", "দাঁড়িপাল্লা", "তদন্ত", "সুষ্ঠু বিচার", "সত্য", "অধিকার")),
    STAMP_REJECT_X("Denied / Unresolved Mark", "নাকচ / জানা যায়নি", StickerCategory.ALERT_SOCIAL, StickerMotion.SHAKE, listOf("reject", "denied", "false", "unknown", "unresolved", "unidentified", "cancel", "নাকচ", "বাতিল", "জানা যায়নি", "অজ্ঞাত", "বন্ধ")),
    ROAD_EXCAVATOR("Construction / Road Work", "সড়ক নির্মাণ / খনন", StickerCategory.CITY_ROAD, StickerMotion.BOUNCE, listOf("excavator", "construction", "highway work", "infrastructure", "project", "নির্মাণ", "প্রকল্প", "সড়ক নির্মাণ", "ভেকু", "খনন", "মেরামত")),
    SUMMIT_FLAG("National Flag & Pride", "পতাকা / রাষ্ট্রীয় মর্যাদা", StickerCategory.FORCES_DEFENSE, StickerMotion.FLOAT, listOf("flag", "national", "patriot", "state honor", "salute", "border guard", "পতাকা", "রাষ্ট্রীয় মর্যাদা", "জাতীয়", "বিজিবি", "সম্মান")),
    SOLDIER_PATROL("Armed Forces Patrol", "সশস্ত্র টহল / অভিযান", StickerCategory.FORCES_DEFENSE, StickerMotion.FLY_ACROSS, listOf("patrol", "guard", "convoy", "commandos", "battalion", "টহল", "অভিযান", "সদস্য", "সৈনিক", "কমান্ডো", "মোতায়েন")),
    AMBUSH_RADAR("Ambush & Threat Radar", "অতর্কিত হামলা / রাডার", StickerCategory.WAR_FIGHT, StickerMotion.SHAKE, listOf("ambush", "trap", "preplanned", "threat", "radar", "conflict", "অতর্কিত", "পূর্বপরিকল্পিত", "ফাঁদ", "সশস্ত্র গোষ্ঠী", "গোলাগুলি")),
    MEMORIAL_STARS("Tribute & Memorial", "স্মরণ ও শ্রদ্ধাঞ্জলি", StickerCategory.FAMILY_LIFE, StickerMotion.FLOAT, listOf("memorial", "tribute", "candle", "martyrdom", "sacrifice", "আত্মত্যাগ", "শ্রদ্ধা", "স্মরণ", "মোমবাতি", "দাহ", "জানাজা")),
    COMMENT_ENGAGE("Opinion & Comment", "মতামত ও মন্তব্য", StickerCategory.ALERT_SOCIAL, StickerMotion.BOUNCE, listOf("comment", "opinion", "feedback", "question", "debate", "প্রশ্ন", "মতামত", "কমেন্ট", "মন্তব্য", "জনমত")),

    DYNAMIC_KEYWORD_CARD("Keyword Badge", "র‍্যান্ডম কিওয়ার্ড কার্ড", StickerCategory.ALERT_SOCIAL, StickerMotion.PULSE, emptyList())
}

data class AnimatedStickerItem(
    val id: String = UUID.randomUUID().toString(),
    val kind: AnimatedStickerKind = AnimatedStickerKind.BREAKING_SIREN,
    val catalogId: String = "",
    val customGifUri: String? = null,
    val label: String = kind.title,
    val calloutBadge: String = "",
    val cardSubtext: String = "",
    val motionCardStyle: MotionCardStyle = MotionCardStyle.NONE,
    val isNegated: Boolean = false,
    val startMs: Long = 0L,
    val endMs: Long = 4000L,
    val xNorm: Float = 0.5f,
    val yNorm: Float = 0.42f,
    val scale: Float = 1.0f,
    val motion: StickerMotion = kind.defaultMotion
)

data class MediaClip(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val type: ClipType,
    val title: String = "Clip",
    val durationMs: Long = 4000L,
    val sourceDurationMs: Long = 4000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 4000L,
    val fitMode: FitMode = FitMode.AUTO_FIT,
    val motionPreset: PhotoMotionPreset = PhotoMotionPreset.ZOOM_IN,
    val transitionOut: NewsTransition = NewsTransition.FLASH_WHITE,
    val filter: NewsFilter = NewsFilter.BROADCAST_CRISP,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val volume: Float = 0.4f,
    val speed: Float = 1.0f,
    val sceneThemeId: String = ""
)

data class TextOverlayItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long = 0L,
    val endMs: Long = 5000L,
    val xNorm: Float = 0.5f,
    val yNorm: Float = 0.28f,
    val scale: Float = 1.0f,
    val style: OverlayStyle = OverlayStyle.RED_PILL,
    val textColorArgb: Long = 0xFFFFFFFFL
)

data class LogoConfig(
    val enabled: Boolean = true,
    val customUri: String? = null,
    val channelTag: String = "",
    val position: LogoPosition = LogoPosition.TOP_RIGHT,
    val sizePercent: Float = 0.13f,
    val opacity: Float = 0.92f,
    val animatedPulse: Boolean = true
)

data class AudioConfig(
    val voiceoverUri: String? = null,
    val voiceoverName: String = "",
    val voiceoverVolume: Float = 1.0f,
    val voiceoverDurationMs: Long = 0L,
    val voiceBoost: Boolean = true,
    val bgmUri: String? = null,
    val bgmName: String = "",
    val bgmPresetId: String? = null,
    val bgmVolume: Float = 0.28f,
    val autoDucking: Boolean = true,
    val sfxOnTransitions: Boolean = true
)

data class NewsTemplate(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val aspectRatio: AspectRatioOption,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val lowerThirdStyle: LowerThirdStyle,
    val defaultBadgeLabel: String,
    val defaultMotionCycle: List<PhotoMotionPreset>,
    val defaultTransitionCycle: List<NewsTransition>,
    val defaultClipDurationMs: Long,
    val defaultFilter: NewsFilter,
    val sampleHeadline: String,
    val sampleTicker: String,
    val defaultBgmPresetId: String
)

data class NewsProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled News Story",
    val templateId: String = "breaking_24",
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_16_9,
    val primaryColorHex: Long = 0xFFE11D48L,
    val accentColorHex: Long = 0xFFF59E0BL,
    val lowerThirdStyle: LowerThirdStyle = LowerThirdStyle.BREAKING_BAR,
    val showLiveBadge: Boolean = true,
    val liveBadgeLabel: String = "BREAKING",
    val headlineText: String = "BREAKING NEWS: MAJOR DEVELOPMENT REPORTED LIVE",
    val subHeadlineText: String = "Exclusive visual report • Field Desk",
    val tickerText: String = "STAY TUNED FOR FULL COVERAGE • REPORT COMPILED BY NEWS DESK • SUBSCRIBE FOR LIVE UPDATES • ",
    val sourceCredit: String = "",
    val scriptText: String = "",
    val showLowerThird: Boolean = true,
    val showTicker: Boolean = true,
    val clips: List<MediaClip> = emptyList(),
    val textOverlays: List<TextOverlayItem> = emptyList(),
    val animatedStickers: List<AnimatedStickerItem> = emptyList(),
    val subtitles: SubtitleStyleConfig = SubtitleStyleConfig(),
    val audio: AudioConfig = AudioConfig(),
    val logo: LogoConfig = LogoConfig(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = clips.sumOf { (it.durationMs / it.speed).toLong().coerceAtLeast(800L) }
}
