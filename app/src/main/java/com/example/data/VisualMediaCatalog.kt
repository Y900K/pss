package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Hybrid Visual Media Resolver for Preloaded Reading Material.
 *
 * Pairs verified public Wikimedia Commons educational photographs (raster JPG/PNG via
 * Special:FilePath for personal study use) with 5 bespoke bundled editorial illustrations
 * stored in res/drawable/ so every single chapter renders rich imagery online AND offline.
 */
data class ResolvedVisualMedia(
    val publicImageUrl: String,
    val bundledImageKey: String,
    @DrawableRes val bundledDrawableRes: Int,
    val caption: String,
    val sourceAttribution: String
)

object VisualMediaCatalog {

    const val KEY_BHEL = "BHEL"
    const val KEY_LABOUR = "LABOUR"
    const val KEY_HRM_OB = "HRM_OB"
    const val KEY_SCM = "SCM"
    const val KEY_APTITUDE = "APTITUDE"

    // Curated public Wikimedia Commons educational raster images (personal study use)
    private const val WIKI_BHEL_PLANT =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Manmohan_Singh_at_the_dedication_ceremony_of_the_BHEL%E2%80%99s_Power_Plant_Piping_Unit_%26_Unit-II_High_Pressure_Boiler_Plant_to_the_Nation,_in_Thirumayam,_Tamil_Nadu._The_Governor_of_Tamil_Nadu,_Dr._K._Rosaiah.jpg?width=900"
    private const val WIKI_BHEL_LEADERSHIP =
        "https://commons.wikimedia.org/wiki/Special:FilePath/The_CMD,_Bharat_Heavy_Electricals_Ltd._(BHEL),_Shri_K._Ravi_Kumar_and_the_CMD,_Nuclear_Power_Corporation_of_India_Ltd._(NPCIL).jpg?width=900"
    private const val WIKI_CONCOR_DADRI =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Container_Corporation_of_India_Limited,_Dadri.jpg?width=900"
    private const val WIKI_CONCOR_CARGO =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Suresh_Prabhakar_Prabhu_inaugurating_the_Perishable_Cargo_Centre_(at_Azadpur_Sabzi_Mandi,_Delhi)_of_Container_Corporation_of_India_(CONCOR)_through_video_conferencing,_at_a_function.jpg?width=900"
    private const val WIKI_SUPREME_COURT =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Supreme_Court_of_India_-_200705.jpg?width=900"
    private const val WIKI_PARLIAMENT =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Sansad_Bhavan_New_Delhi.jpg?width=900"
    private const val WIKI_MASLOW_PNG =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Maslow%27s_hierarchy_of_needs.png?width=900"
    private const val WIKI_WAREHOUSE_RACKS =
        "https://commons.wikimedia.org/wiki/Special:FilePath/Modern_warehouse_with_pallet_rack_storage_system.jpg?width=900"
    private const val WIKI_POWER_PLANT =
        "https://commons.wikimedia.org/wiki/Special:FilePath/NTPC_Dadri_Power_Plant.jpg?width=900"

    @DrawableRes
    fun drawableForKey(key: String): Int = when (key.uppercase()) {
        KEY_BHEL -> R.drawable.img_banner_bhel_industry
        KEY_LABOUR -> R.drawable.img_banner_labour_codes
        KEY_HRM_OB -> R.drawable.img_banner_hrm_ob
        KEY_SCM -> R.drawable.img_banner_scm_warehousing
        KEY_APTITUDE -> R.drawable.img_banner_aptitude_cbt
        else -> R.drawable.img_banner_hrm_ob
    }

    fun inferKeyForTopic(topicId: String, domain: String, examTag: String = ""): String {
        val idLower = topicId.lowercase()
        val domLower = domain.lowercase()
        val tagUpper = examTag.uppercase()
        return when {
            idLower.startsWith("bhel_") || tagUpper.contains("BHEL") -> KEY_BHEL
            domLower.contains("labour") || domLower.contains("industrial") || idLower.startsWith("labour_") || idLower.startsWith("ir_") ||
                idLower.startsWith("hr_statutory") || idLower.startsWith("hr_contract") ||
                idLower.startsWith("hb_06") || idLower.startsWith("hb_07") || idLower.startsWith("hb_08") ||
                idLower.startsWith("hb_09") || idLower.startsWith("hb_14") -> KEY_LABOUR
            domLower.contains("supply chain") || domLower.contains("warehousing") || domLower.contains("marketing") ||
                idLower.startsWith("scm_") || idLower.startsWith("mkt_") || idLower.startsWith("concor_") -> KEY_SCM
            domLower.contains("quant") || domLower.contains("reasoning") || domLower.contains("english") ||
                idLower.startsWith("quant_") || idLower.startsWith("reas_") || idLower.startsWith("ga_") ||
                idLower.startsWith("hb_15") || idLower.startsWith("hb_16") -> KEY_APTITUDE
            else -> KEY_HRM_OB
        }
    }

    fun resolveMedia(
        topicId: String,
        domain: String,
        examTag: String = "",
        explicitUrl: String = "",
        explicitKey: String = "",
        explicitCaption: String = ""
    ): ResolvedVisualMedia {
        val key = explicitKey.ifBlank { inferKeyForTopic(topicId, domain, examTag) }
        val drawableRes = drawableForKey(key)

        val (defaultUrl, defaultCaption, defaultSource) = when {
            topicId == "bhel_2026_maharatna_pi" || topicId == "bhel_2026_ugc_net55_shrm" -> Triple(
                WIKI_BHEL_LEADERSHIP,
                "Bharat Heavy Electricals Limited (BHEL) Maharatna leadership & strategic energy collaboration — key context for HR & 25% Personal Interview.",
                "Wikimedia Commons · PIB India (Public Domain / GODL-India)"
            )
            topicId.startsWith("bhel_") || key == KEY_BHEL -> Triple(
                WIKI_BHEL_PLANT,
                "Bharat Heavy Electricals Limited (BHEL) High Pressure Boiler & Piping Manufacturing Unit — real heavy-engineering plant context for ET (HR).",
                "Wikimedia Commons · PIB India (GODL-India)"
            )
            topicId == "concor_icd_ir_uncommon" || topicId == "scm_tqm_bullwhip_logistics" -> Triple(
                WIKI_CONCOR_DADRI,
                "Container Corporation of India (CONCOR) Inland Container Depot, Dadri — multimodal logistics & terminal HR/IR case reference.",
                "Wikimedia Commons · Public Contributor Photo"
            )
            topicId == "scm_warehousing_eoq_abc" || topicId == "mkt_stp_7ps_services" || topicId == "mkt_plc_bcg_pricing" -> Triple(
                if (topicId == "scm_warehousing_eoq_abc") WIKI_WAREHOUSE_RACKS else WIKI_CONCOR_CARGO,
                if (topicId == "scm_warehousing_eoq_abc")
                    "High-bay pallet warehousing & FIFO/FEFO inventory racking — visual reference for CWC EOQ, ABC/VED & Cold-Chain operations."
                else
                    "Perishable cargo & cold-chain warehousing operations — real PSU services marketing (7Ps & Physical Evidence) reference.",
                "Wikimedia Commons · Educational Visual"
            )
            topicId == "ob_motivation_theories" -> Triple(
                WIKI_MASLOW_PNG,
                "Maslow's 5-Tier Hierarchy of Needs — foundational Content Motivation framework tested across BHEL, CWC, CONCOR & NTPC HR exams.",
                "Wikimedia Commons · Open Educational Diagram"
            )
            topicId == "ntpc_cil_mines_zero_neg" -> Triple(
                WIKI_POWER_PLANT,
                "NTPC Dadri Thermal & Energy Complex — Maharatna power/mining workplace backdrop for OSHWC safety & high-volume CBT tactics.",
                "Wikimedia Commons · Educational Photo"
            )
            topicId == "labour_four_codes_map" || topicId == "labour_code_wages_2019" || topicId == "ga_psu_governance_warehousing" -> Triple(
                WIKI_PARLIAMENT,
                "Parliament of India (Sansad Bhavan), New Delhi — legislative origin of the 4 New Labour Codes (2019–2020), RTI Act & Warehousing Act.",
                "Wikimedia Commons · Public Architectural Photo"
            )
            key == KEY_LABOUR -> Triple(
                WIKI_SUPREME_COURT,
                "Supreme Court of India — landmark adjudicatory authority on Industrial Disputes, Natural Justice (Audi Alteram Partem) & Labour Welfare.",
                "Wikimedia Commons · Public Architectural Photo"
            )
            else -> Triple(
                "",
                "Editorial Visual Study Banner — tailored for rapid visual recall across PSU HR & Management CBT chapters.",
                "Bundled Offline Editorial Illustration"
            )
        }

        val finalUrl = explicitUrl.ifBlank { defaultUrl }
        val finalCaption = explicitCaption.ifBlank { defaultCaption }
        val finalSource = if (finalUrl.isNotBlank()) defaultSource else "Bundled Offline Editorial Illustration"

        return ResolvedVisualMedia(
            publicImageUrl = finalUrl,
            bundledImageKey = key,
            bundledDrawableRes = drawableRes,
            caption = finalCaption,
            sourceAttribution = finalSource
        )
    }

    /**
     * Parses a topic's prefix tag (`[COMMON · ALL PSU HR]`, `[BHEL ET-HR · UNCOMMON]`, etc.)
     * into (badgeLabel, isCommon, cleanBodyTitle) for crisp visual rendering in Learn & Reader.
     */
    fun parseTopicScopePrefix(title: String, examTag: String): Triple<String, Boolean, String> {
        val trimmed = title.trim()
        if (trimmed.startsWith("[") && trimmed.contains("]")) {
            val endIdx = trimmed.indexOf(']')
            val rawBadge = trimmed.substring(1, endIdx).trim()
            val body = trimmed.substring(endIdx + 1).trim()
            val isCommon = rawBadge.contains("COMMON", ignoreCase = true) && !rawBadge.contains("UNCOMMON", ignoreCase = true)
            return Triple(rawBadge, isCommon, body.ifBlank { trimmed })
        }
        val isCommon = examTag.equals("BOTH", ignoreCase = true) || examTag.equals("COMMON", ignoreCase = true)
        val fallbackBadge = when {
            isCommon -> "COMMON · ALL PSU HR"
            examTag.contains("BHEL", ignoreCase = true) -> "BHEL ET-HR · UNCOMMON"
            examTag.equals("CWC", ignoreCase = true) -> "CWC PG · UNCOMMON"
            examTag.equals("CONCOR", ignoreCase = true) -> "CONCOR HR · UNCOMMON"
            else -> "$examTag · UNCOMMON"
        }
        return Triple(fallbackBadge, isCommon, trimmed)
    }
}
