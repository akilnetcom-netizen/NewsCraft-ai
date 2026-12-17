package com.example.engine

import com.example.model.AnimatedStickerKind
import com.example.model.AutoContentStyle
import com.example.model.StickerCategory

/**
 * Semantic topic-cluster matcher for the procedural Motion Graphics Pack.
 * Maps arbitrary Bengali & English scripts (news, geopolitics, crime, business,
 * science, education, sports, Islamic, comedy) onto crisp animated 2D/SVG scenes
 * so unmatched online scripts never degrade into repetitive keyword cards or toy stickers.
 */
object MotionPackTopicMatcher {

    enum class TopicCluster(val bnTag: String) {
        DIPLOMACY_FOREIGN("আন্তর্জাতিক কূটনীতি"),
        STATS_SURVEY_DATA("পরিসংখ্যান ও বিশ্লেষণ"),
        CALENDAR_TIMELINE("সময়রেখা ও তারিখ"),
        ECONOMY_MARKET("অর্থনীতি ও বাজার"),
        CRIME_INVESTIGATION("তদন্ত ও অপরাধ"),
        JUDICIARY_LAW("আদালত ও আইন"),
        POLITICS_CIVIC("সংসদ ও রাজনীতি"),
        INFRASTRUCTURE_TRANSIT("পরিবহন ও অবকাঠামো"),
        TRADE_INDUSTRY_PORT("বাণিজ্য ও শিল্প"),
        WAR_DEFENSE_GEO("প্রতিরক্ষা ও সীমান্ত"),
        DISASTER_CLIMATE("দুর্যোগ ও জলবায়ু"),
        TECH_AI_CYBER("প্রযুক্তি ও এআই"),
        HEALTH_MEDICAL("স্বাস্থ্য ও চিকিৎসা"),
        EDUCATION_RESEARCH("শিক্ষা ও গবেষণা"),
        SPORTS_ARENA("ক্রীড়াঙ্গন"),
        ISLAMIC_MORAL("ইসলামিক ও নৈতিকতা"),
        ROAST_SATIRE("রোস্ট ও বিশ্লেষণ"),
        FUNNY_VIRAL("ভাইরাল ও বিনোদন"),
        GENERAL_PRESS_DESK("সংবাদ বিশ্লেষণ")
    }

    private val toyKindsBlockedOnSerious: Set<AnimatedStickerKind> = setOf(
        AnimatedStickerKind.REACTION_EMOJI,
        AnimatedStickerKind.COMIC_POP_TEXT,
        AnimatedStickerKind.CARTOON_HERO,
        AnimatedStickerKind.GHOST_SPOOKY,
        AnimatedStickerKind.CLOWN_EXPOSE_BADGE,
        AnimatedStickerKind.LAUGH_LOL_BURST,
        AnimatedStickerKind.CELEBRATION_CONFETTI,
        AnimatedStickerKind.SUBSCRIBE_CTA,
        AnimatedStickerKind.FOLLOW_SUBSCRIBE_PILL
    )

    private val clusterRules: List<Pair<TopicCluster, List<String>>> = listOf(
        TopicCluster.DIPLOMACY_FOREIGN to listOf(
            "কূটনীতি", "বৈদেশিক", "দূতাবাস", "রাষ্ট্রদূত", "জাতিসংঘ", "সমঝোতা", "দ্বিপাক্ষিক",
            "চুক্তি", "যুদ্ধবিরতি", "নিষেধাজ্ঞা", "পররাষ্ট্র", "সম্মেলন", "diplomacy", "treaty",
            "bilateral", "ambassador", "un ", "sanction", "ceasefire", "foreign"
        ),
        TopicCluster.STATS_SURVEY_DATA to listOf(
            "শতাংশ", "জরিপ", "সমীক্ষা", "পরিসংখ্যান", "প্রতিবেদন", "তালিকা", "হিসাব", "র‍্যাংকিং",
            "গবেষণা", "মাথাপিছু", "কোটি", "লাখ", "হাজার", "সূচক", "percent", "survey", "report",
            "data", "billion", "million", "stat"
        ),
        TopicCluster.CALENDAR_TIMELINE to listOf(
            "তারিখ", "সপ্তাহ", "মাস", "বছর", "ইতিহাস", "সময়সীমা", "দিন", "আগামীকাল", "গতকাল",
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর",
            "অক্টোবর", "নভেম্বর", "ডিসেম্বর", "calendar", "timeline", "deadline", "schedule"
        ),
        TopicCluster.WAR_DEFENSE_GEO to listOf(
            "যুদ্ধ", "হামলা", "বিস্ফোরণ", "ক্ষেপণাস্ত্র", "ড্রোন", "সীমান্ত", "সেনা", "বিজিবি",
            "রাডার", "বিমানবাহিনী", "নৌবাহিনী", "সংঘাত", "গাজা", "ইউক্রেন", "missile", "drone",
            "military", "border", "radar", "strike"
        ),
        TopicCluster.CRIME_INVESTIGATION to listOf(
            "তদন্ত", "পুলিশ", "র‍্যাব", "সিআইডি", "অভিযান", "আলামত", "গ্রেপ্তার", "আটক", "মামলা",
            "হত্যা", "খুন", "চুরি", "ডাকাতি", "ছিনতাই", "প্রতারণা", "দুর্নীতি", "ঘুষ", "গুজব",
            "রহস্য", "আতঙ্ক", "police", "crime", "arrest", "investigation", "scam", "fraud"
        ),
        TopicCluster.JUDICIARY_LAW to listOf(
            "আদালত", "বিচার", "হাইকোর্ট", "সুপ্রিম", "রায়", "জামিন", "আইনজীবী", "সংবিধান",
            "ন্যায়বিচার", "court", "verdict", "judge", "justice", "law", "constitutional"
        ),
        TopicCluster.POLITICS_CIVIC to listOf(
            "সংসদ", "সরকার", "মন্ত্রণালয়", "প্রধানমন্ত্রী", "উপদেষ্টা", "নির্বাচন", "ভোট", "দল",
            "সমাবেশ", "বিক্ষোভ", "দাবি", "প্রেস ব্রিফিং", "parliament", "government", "election",
            "minister", "policy", "cabinet"
        ),
        TopicCluster.TRADE_INDUSTRY_PORT to listOf(
            "আমদানি", "রপ্তানি", "বন্দর", "চট্টগ্রাম বন্দর", "মোংলা", "পোশাক", "কারখানা", "শিল্প",
            "উৎপাদন", "সরবরাহ", "export", "import", "port", "cargo", "factory", "supply"
        ),
        TopicCluster.ECONOMY_MARKET to listOf(
            "বাজার", "মূল্যবৃদ্ধি", "দাম", "টাকা", "ডলার", "ব্যাংক", "বাজেট", "মুদ্রাস্ফীতি",
            "রেমিট্যান্স", "শেয়ার", "ব্যবসা", "বিনিয়োগ", "জিডিপি", "ঋণ", "bank", "market",
            "inflation", "economy", "budget", "trade", "business"
        ),
        TopicCluster.INFRASTRUCTURE_TRANSIT to listOf(
            "সড়ক", "মহাসড়ক", "রেল", "মেট্রোরেল", "বাস", "যানজট", "সেতু", "ব্রিজে", "ফ্লাইওভার",
            "বিমানবন্দর", "উন্নয়ন", "প্রকল্প", "road", "highway", "metro", "train", "bridge", "transit"
        ),
        TopicCluster.TECH_AI_CYBER to listOf(
            "প্রযুক্তি", "এআই", "কৃত্রিম বুদ্ধিমত্তা", "ইন্টারনেট", "অ্যাপ", "সফটওয়্যার", "ডিজিটাল",
            "সাইবার", "হ্যাক", "স্যাটেলাইট", "কম্পিউটার", "সার্ভার", "tech", "ai", "cyber", "app"
        ),
        TopicCluster.HEALTH_MEDICAL to listOf(
            "হাসপাতাল", "চিকিৎসা", "ডাক্তার", "রোগী", "স্বাস্থ্য", "ওষুধ", "অ্যাম্বুলেন্স", "আহত",
            "ডেঙ্গু", "ভাইরাস", "ভ্যাকসিন", "hospital", "medical", "doctor", "health", "patient"
        ),
        TopicCluster.DISASTER_CLIMATE to listOf(
            "বন্যা", "ঘূর্ণিঝড়", "বৃষ্টি", "নদী", "ভাঙন", "তাপপ্রবাহ", "আবহাওয়া", "ভূমিকম্প",
            "আগুন", "অগ্নিকাণ্ড", "দুর্যোগ", "flood", "cyclone", "storm", "climate", "fire"
        ),
        TopicCluster.EDUCATION_RESEARCH to listOf(
            "শিক্ষা", "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "পরীক্ষা", "বৃত্তি", "গবেষণা", "বই",
            "সিলেবাস", "ফলাফল", "শিক্ষার্থী", "education", "university", "exam", "scholarship"
        ),
        TopicCluster.SPORTS_ARENA to listOf(
            "ক্রিকেট", "ফুটবল", "খেলা", "টুর্নামেন্ট", "বিশ্বকাপ", "গোল", "উইকেট", "ম্যাচ",
            "চ্যাম্পিয়ন", "স্টেডিয়াম", "cricket", "football", "match", "sports", "trophy"
        ),
        TopicCluster.ISLAMIC_MORAL to listOf(
            "ইসলাম", "কুরআন", "হাদিস", "নামাজ", "মসজিদ", "রোজা", "ঈদ", "হজ", "দোয়া", "শোকরিয়া",
            "নৈতিকতা", "islam", "quran", "mosque", "prayer"
        )
    )

    private val clusterVisualPools: Map<TopicCluster, List<AnimatedStickerKind>> = mapOf(
        TopicCluster.DIPLOMACY_FOREIGN to listOf(
            AnimatedStickerKind.DIPLOMACY_MULTI_FLAG,
            AnimatedStickerKind.POL_DIPLOMACY_PLANE_SHIP,
            AnimatedStickerKind.PEACE_DIPLOMACY,
            AnimatedStickerKind.GLOBE_TRADE,
            AnimatedStickerKind.SPLIT_BORDER_FACEOFF,
            AnimatedStickerKind.SVG_GLOBE_GEO
        ),
        TopicCluster.STATS_SURVEY_DATA to listOf(
            AnimatedStickerKind.STAT_QUADRANT_2X2,
            AnimatedStickerKind.ADV_BAR_RACE_COMPARE,
            AnimatedStickerKind.ADV_KPI_SPEEDOMETER,
            AnimatedStickerKind.FACT_CHECKLIST_2X2_GRID,
            AnimatedStickerKind.SVG_FINANCE_CHART,
            AnimatedStickerKind.PIE_STATS_CHART
        ),
        TopicCluster.CALENDAR_TIMELINE to listOf(
            AnimatedStickerKind.CALENDAR_DATE_SPAN,
            AnimatedStickerKind.ADV_TIMELINE_MILESTONES_4,
            AnimatedStickerKind.FACT_YEAR_TIMELINE_SLIDER,
            AnimatedStickerKind.TIMELINE_MILESTONE_ARC,
            AnimatedStickerKind.SVG_TIMELINE_CLOCK
        ),
        TopicCluster.WAR_DEFENSE_GEO to listOf(
            AnimatedStickerKind.DEF_TACTICAL_BRIEF_MAP,
            AnimatedStickerKind.DEF_RADAR_UFO_LOCK,
            AnimatedStickerKind.ADV_GEO_PIN_RADAR,
            AnimatedStickerKind.SVG_CRISIS_SHIELD,
            AnimatedStickerKind.BORDER_COUNTRY_MAP,
            AnimatedStickerKind.DRONE_BORDER_FLEET
        ),
        TopicCluster.CRIME_INVESTIGATION to listOf(
            AnimatedStickerKind.MAGNIFY_INSPECT,
            AnimatedStickerKind.CCTV_CAMERA,
            AnimatedStickerKind.ADV_RISK_MATRIX_GRID,
            AnimatedStickerKind.INFO_STAMP_TABLE,
            AnimatedStickerKind.HANDCUFFS_ARREST,
            AnimatedStickerKind.ADV_FLOWCHART_DECISION
        ),
        TopicCluster.JUDICIARY_LAW to listOf(
            AnimatedStickerKind.JUSTICE_SCALE,
            AnimatedStickerKind.FLAT_SCALES_BALANCE,
            AnimatedStickerKind.SVG_PARLIAMENT_CIVIC,
            AnimatedStickerKind.QUOTE_CALLOUT_BOX,
            AnimatedStickerKind.VERIFY_APPROVAL_STAMP
        ),
        TopicCluster.POLITICS_CIVIC to listOf(
            AnimatedStickerKind.SVG_PARLIAMENT_CIVIC,
            AnimatedStickerKind.ADV_PERSONA_QUOTE_SPLIT,
            AnimatedStickerKind.POL_RALLY_PODIUM_CROWD,
            AnimatedStickerKind.SVG_NEWS_MIC_PRESS,
            AnimatedStickerKind.CROWD_PEOPLE,
            AnimatedStickerKind.ELI5_CAPITOL_VS_TEASTALL
        ),
        TopicCluster.TRADE_INDUSTRY_PORT to listOf(
            AnimatedStickerKind.SHIP_GEAR_SCHOLAR,
            AnimatedStickerKind.ADV_SUPPLY_CHAIN_NODES,
            AnimatedStickerKind.SVG_CARGO_TRANSIT,
            AnimatedStickerKind.SVG_FACTORY_POWER,
            AnimatedStickerKind.FLAT_GLOBE_TRADE_ARC
        ),
        TopicCluster.ECONOMY_MARKET to listOf(
            AnimatedStickerKind.SVG_FINANCE_CHART,
            AnimatedStickerKind.STAT_QUADRANT_2X2,
            AnimatedStickerKind.CHART_UP,
            AnimatedStickerKind.COIN_STACK_GROW,
            AnimatedStickerKind.ADV_BAR_RACE_COMPARE,
            AnimatedStickerKind.INFLATION_TAG
        ),
        TopicCluster.INFRASTRUCTURE_TRANSIT to listOf(
            AnimatedStickerKind.SVG_CARGO_TRANSIT,
            AnimatedStickerKind.FLAT_BRIDGE_TRAIN,
            AnimatedStickerKind.MAP_PIN_ROUTE,
            AnimatedStickerKind.ROAD_EXCAVATOR,
            AnimatedStickerKind.ADV_PIPELINE_STAGES
        ),
        TopicCluster.TECH_AI_CYBER to listOf(
            AnimatedStickerKind.ADV_AI_CORE_SYNAPSE,
            AnimatedStickerKind.SVG_AI_BRAIN_NET,
            AnimatedStickerKind.CYBER_LOCK_VAULT,
            AnimatedStickerKind.FLAT_SATELLITE_DISH,
            AnimatedStickerKind.SERVER_RACK_STREAM
        ),
        TopicCluster.HEALTH_MEDICAL to listOf(
            AnimatedStickerKind.SVG_MEDICAL_AID,
            AnimatedStickerKind.HOSPITAL,
            AnimatedStickerKind.DNA_HELIX_SCIENCE,
            AnimatedStickerKind.INJURED_MEDICAL,
            AnimatedStickerKind.STAT_QUADRANT_2X2
        ),
        TopicCluster.DISASTER_CLIMATE to listOf(
            AnimatedStickerKind.SVG_CLIMATE_NATURE,
            AnimatedStickerKind.WEATHER_RADAR_DOPPLER,
            AnimatedStickerKind.ADV_ALERT_BROADCAST_HUB,
            AnimatedStickerKind.FIRE_FLAME,
            AnimatedStickerKind.RIVER_WAVES
        ),
        TopicCluster.EDUCATION_RESEARCH to listOf(
            AnimatedStickerKind.SVG_EDUCATION_BOOK,
            AnimatedStickerKind.SHIP_GEAR_SCHOLAR,
            AnimatedStickerKind.STAT_QUADRANT_2X2,
            AnimatedStickerKind.FLAT_IDEA_BULB,
            AnimatedStickerKind.FACT_CHECKLIST_2X2_GRID
        ),
        TopicCluster.SPORTS_ARENA to listOf(
            AnimatedStickerKind.SVG_ATHLETE_SPORTS,
            AnimatedStickerKind.SPOTLIGHT_TROPHY,
            AnimatedStickerKind.CALENDAR_DATE_SPAN,
            AnimatedStickerKind.SPORTS_TROPHY,
            AnimatedStickerKind.ADV_KPI_SPEEDOMETER
        ),
        TopicCluster.ISLAMIC_MORAL to listOf(
            AnimatedStickerKind.MOSQUE_ISLAMIC,
            AnimatedStickerKind.MORAL_DUA_HANDS_CHARACTER,
            AnimatedStickerKind.HADITH_BOOK_CARD,
            AnimatedStickerKind.CRESCENT_RAMADAN,
            AnimatedStickerKind.QUOTE_CALLOUT_BOX
        ),
        TopicCluster.ROAST_SATIRE to listOf(
            AnimatedStickerKind.ROAST_FIRE_MIC,
            AnimatedStickerKind.CAP_LIE_DETECTOR,
            AnimatedStickerKind.QUOTE_CALLOUT_BOX,
            AnimatedStickerKind.ADV_BEFORE_AFTER_SLIDER,
            AnimatedStickerKind.SARCASM_EYEROLL
        ),
        TopicCluster.FUNNY_VIRAL to listOf(
            AnimatedStickerKind.LAUGH_LOL_BURST,
            AnimatedStickerKind.MEME_SHOCK_EYES,
            AnimatedStickerKind.SPOTLIGHT_TROPHY,
            AnimatedStickerKind.CELEBRATION_CONFETTI
        ),
        TopicCluster.GENERAL_PRESS_DESK to listOf(
            AnimatedStickerKind.SVG_NEWS_MIC_PRESS,
            AnimatedStickerKind.ADV_PERSONA_QUOTE_SPLIT,
            AnimatedStickerKind.ADV_GEO_PIN_RADAR,
            AnimatedStickerKind.STAT_QUADRANT_2X2,
            AnimatedStickerKind.NEWS_CLIPPING_3D,
            AnimatedStickerKind.FACT_STRATEGY_3STEP_STACK,
            AnimatedStickerKind.SVG_PEOPLE_CROWD,
            AnimatedStickerKind.ADV_FLOWCHART_DECISION
        )
    )

    fun isSeriousStyle(style: AutoContentStyle): Boolean = when (style) {
        AutoContentStyle.ROASTING_NEWS, AutoContentStyle.FUNNY_MEME -> false
        else -> true
    }

    fun isToyStickerBlockedOnSerious(kind: AnimatedStickerKind, style: AutoContentStyle): Boolean {
        return isSeriousStyle(style) && kind in toyKindsBlockedOnSerious
    }

    fun classifyTopicCluster(text: String, style: AutoContentStyle): TopicCluster {
        val folded = text.lowercase()
        var bestCluster: TopicCluster? = null
        var bestHits = 0
        for ((cluster, keywords) in clusterRules) {
            val hits = keywords.count { kw -> folded.contains(kw) }
            if (hits > bestHits) {
                bestHits = hits
                bestCluster = cluster
            }
        }
        if (bestCluster != null && bestHits > 0) return bestCluster

        return when (style) {
            AutoContentStyle.ROASTING_NEWS -> TopicCluster.ROAST_SATIRE
            AutoContentStyle.FUNNY_MEME -> TopicCluster.FUNNY_VIRAL
            AutoContentStyle.SPORTS -> TopicCluster.SPORTS_ARENA
            AutoContentStyle.BUSINESS -> TopicCluster.ECONOMY_MARKET
            AutoContentStyle.WAR_CONFLICT, AutoContentStyle.DEFENSE_GEO_2D -> TopicCluster.WAR_DEFENSE_GEO
            AutoContentStyle.ACCIDENT_CRIME -> TopicCluster.CRIME_INVESTIGATION
            AutoContentStyle.EDUCATION -> TopicCluster.EDUCATION_RESEARCH
            AutoContentStyle.ISLAMIC_MORAL_STORY -> TopicCluster.ISLAMIC_MORAL
            AutoContentStyle.POLITICAL_EXPLAINER_2D -> TopicCluster.POLITICS_CIVIC
            else -> TopicCluster.GENERAL_PRESS_DESK
        }
    }

    fun pickMotionGraphicForBeat(
        beatText: String,
        parentText: String,
        style: AutoContentStyle,
        beatIndex: Int,
        lastPrimaryKind: AnimatedStickerKind?,
        recentKinds: Collection<AnimatedStickerKind>,
        hasNumberOrMetric: Boolean
    ): AnimatedStickerKind {
        val combined = "$beatText $parentText"
        val cluster = classifyTopicCluster(combined, style)
        val basePool = clusterVisualPools[cluster]
            ?: clusterVisualPools.getValue(TopicCluster.GENERAL_PRESS_DESK)

        val enrichedPool = if (hasNumberOrMetric && AnimatedStickerKind.STAT_QUADRANT_2X2 !in basePool) {
            listOf(AnimatedStickerKind.STAT_QUADRANT_2X2, AnimatedStickerKind.ADV_BAR_RACE_COMPARE) + basePool
        } else {
            basePool
        }

        val fresh = enrichedPool.filter { k ->
            k != lastPrimaryKind &&
                k !in recentKinds &&
                !isToyStickerBlockedOnSerious(k, style)
        }
        if (fresh.isNotEmpty()) {
            return fresh[beatIndex % fresh.size]
        }

        val nonImmediateRepeat = enrichedPool.filter { k ->
            k != lastPrimaryKind && !isToyStickerBlockedOnSerious(k, style)
        }
        if (nonImmediateRepeat.isNotEmpty()) {
            return nonImmediateRepeat[beatIndex % nonImmediateRepeat.size]
        }

        val safeGeneral = clusterVisualPools.getValue(TopicCluster.GENERAL_PRESS_DESK)
            .filter { it != lastPrimaryKind }
        return safeGeneral[beatIndex % safeGeneral.size]
    }
}
