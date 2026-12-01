package com.example.data

import java.util.Locale

/**
 * Enforces strict personal eligibility rules:
 * - INCLUDE: Regular / full-time PSU & Govt HR / Management Trainee / Executive Trainee /
 *            Officer (E0-E1) opportunities open to candidates with UP TO 1+ year experience (0 to 1-2 yrs).
 * - EXCLUDE: Internships, Apprenticeships (NATS/NAPS/GAT), Industrial Training, Summer/Winter Interns,
 *            and senior posts requiring 3+ / 5+ years of experience.
 */
object OpportunityEligibilityFilter {

    private val bannedRoleKeywords = listOf(
        "intern",
        "internship",
        "apprentice",
        "apprenticeship",
        "nats",
        "naps",
        "graduate apprentice",
        "diploma apprentice",
        "trade apprentice",
        "industrial training",
        "summer trainee",
        "winter trainee",
        "vocational trainee",
        "student trainee",
        "senior manager",
        "deputy general manager",
        "general manager",
        "chief manager",
        "dgm",
        "agm",
        "vp hr"
    )

    private val bannedRoleRegex: Regex = Regex(
        """\b(?:${bannedRoleKeywords.joinToString("|") { Regex.escape(it) }})\b""",
        RegexOption.IGNORE_CASE
    )

    private val excessiveExpRegex = Regex(
        """\b([3-9]|[1-9][0-9])\s*(\+|plus|to|-|–)?\s*(yrs?|years?)\b""",
        RegexOption.IGNORE_CASE
    )

    fun isEligible(alert: JobOpeningAlert): Boolean {
        val combined = "${alert.organization} ${alert.roleTitle} ${alert.experienceRequired}".lowercase(Locale.US)
        if (bannedRoleRegex.containsMatchIn(combined)) {
            return false
        }
        // Reject roles requiring 3+ years minimum experience (allow 0-1, 0-2, 1+, up to 1+ yr, fresher)
        val expLower = alert.experienceRequired.lowercase(Locale.US)
        val match = excessiveExpRegex.find(expLower)
        if (match != null) {
            // Allow ranges starting at 0 or 1 like "0-3" only if explicitly starts with 0 or 1
            if (!expLower.contains("0-") && !expLower.contains("0–") && !expLower.contains("0 to") &&
                !expLower.contains("fresher") && !expLower.contains("1+")
            ) {
                return false
            }
        }
        return alert.organization.isNotBlank() && alert.roleTitle.isNotBlank()
    }

    fun filterAndEnsure(alerts: List<JobOpeningAlert>, minCount: Int = 3): List<JobOpeningAlert> {
        val valid = alerts.filter { isEligible(it) }.distinctBy {
            "${it.organization.lowercase(Locale.US)}|${it.roleTitle.lowercase(Locale.US)}"
        }.toMutableList()

        if (valid.size < minCount) {
            for (fallback in verifiedUpTo1YrOpportunities) {
                if (valid.size >= minCount) break
                val alreadyPresent = valid.any {
                    it.organization.equals(fallback.organization, ignoreCase = true)
                }
                if (!alreadyPresent) {
                    valid.add(fallback)
                }
            }
        }
        return valid.take(6)
    }

    val verifiedUpTo1YrOpportunities: List<JobOpeningAlert> = listOf(
        JobOpeningAlert(
            organization = "Bharat Heavy Electricals Limited (BHEL)",
            roleTitle = "Executive Trainee (HR) — Recruitment 2026–27 (PG Regular)",
            experienceRequired = "0–1+ Yr Exp (PG/MBA HR Regular Full-Time)",
            portalHint = "careers.bhel.in",
            syllabusOverlap = "240Q/150m CBT (120 HR/UGC-NET 55 + 50 Reas/Num + 50 Eng + 20 GK) • 75:25 PI"
        ),
        JobOpeningAlert(
            organization = "CWC (Central Warehousing Corp.)",
            roleTitle = "Management Trainee (General / HR — PG Level)",
            experienceRequired = "0–1+ Yr Exp (MBA / PG Regular Full-Time)",
            portalHint = "cewacor.nic.in → Careers",
            syllabusOverlap = "HR/IR + Marketing + Warehousing/SCM + DI & Reasoning"
        ),
        JobOpeningAlert(
            organization = "CONCOR (Container Corp. of India)",
            roleTitle = "Management Trainee / Sr. Executive (HR & P&A)",
            experienceRequired = "Fresher to 1+ Yr HR Exp (Regular Cadre)",
            portalHint = "concorindia.co.in → Recruitment",
            syllabusOverlap = "50% Core HR & 4 Labour Codes + 50% Aptitude"
        ),
        JobOpeningAlert(
            organization = "NTPC Limited",
            roleTitle = "Executive Trainee / Assistant Officer (HR — E0/E1)",
            experienceRequired = "0–1+ Yr HR Exp (Full-Time Regular Post)",
            portalHint = "careers.ntpc.co.in",
            syllabusOverlap = "UGC-NET Code 55 · Labour Codes · OB & IR"
        ),
        JobOpeningAlert(
            organization = "ONGC / IOCL / GAIL",
            roleTitle = "HR Executive / HR Officer (E1 Entry Cadre)",
            experienceRequired = "Fresher / Up to 1+ Yr Post-PG HR Exp",
            portalHint = "ongcindia.com / iocl.com / gailonline.com",
            syllabusOverlap = "HRM, Labour Laws, Compensation, Training & Aptitude"
        ),
        JobOpeningAlert(
            organization = "AAI (Airports Authority of India)",
            roleTitle = "Junior Executive (Human Resources — E1)",
            experienceRequired = "0–1+ Yr Exp (MBA HR Full-Time)",
            portalHint = "aai.aero → Careers",
            syllabusOverlap = "HR Core, Industrial Relations, English, Quant & Reasoning"
        )
    )

    val examLockPresets: List<ExamPreset> = listOf(
        ExamPreset(
            id = "exam_bhel_et_hr_2026",
            cohortKey = "BHEL_ET_HR_2026",
            organization = "Bharat Heavy Electricals Limited (BHEL)",
            postTitle = "Executive Trainee (HR) — Recruitment 2026–27",
            experienceBand = "0–1+ Yr Exp (PG/MBA HR Regular Full-Time)",
            patternSummary = "240 Qs | 240 Marks | 150m | -0.25 Neg (120 HR/NET-55 + 50 Reas/Num + 50 Eng + 20 GK) | 75% CBT + 25% PI",
            targetScore = "178 / 240",
            negativeMarking = 0.25,
            totalQuestions = 240,
            durationMinutes = 150,
            coreDomains = listOf(
                "Labour Codes & Legislation",
                "Industrial Relations & Disputes",
                "HRM & Strategic HR",
                "Organizational Behaviour & OD",
                "HRD, Training & Welfare",
                "Quant & Data Interpretation",
                "Reasoning & Computer Aptitude",
                "English & PSU General Awareness"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 56.0, "~134 / 240", "Baseline CBT clearance across 240 Qs"),
                ExamCutoffTier("Interview Shortlist (1:7)", 68.0, "~163 / 240", "Typical 1:7 CBT shortlist zone for BHEL HR Panel"),
                ExamCutoffTier("Safe Final Merit (75:25)", 74.0, "~178 / 240", "Strong 75% CBT lead before 25% Personal Interview"),
                ExamCutoffTier("Top-10 Maharatna Rank", 82.0, "~197 / 240", "Elite speed (~37.5 sec/Q) & near-zero negative leak")
            )
        ),
        ExamPreset(
            id = "exam_cwc_mt_gen",
            cohortKey = "CWC_MT_GENERAL",
            organization = "CWC (Central Warehousing Corp.)",
            postTitle = "Management Trainee (General) — PG Level",
            experienceBand = "0–1+ Yr Exp (PG Full-Time)",
            patternSummary = "200 Qs | 235 Marks | 180m Sectional | -0.25 Neg (65 HR+Mkt+SCM)",
            targetScore = "168 / 235",
            negativeMarking = 0.25,
            totalQuestions = 200,
            durationMinutes = 180,
            coreDomains = listOf(
                "Labour Codes & Legislation",
                "HRM & Strategic HR",
                "Marketing Management (CWC PG)",
                "Supply Chain & Warehousing (CWC PG)",
                "Quant & Data Interpretation",
                "Reasoning & Computer Aptitude",
                "English & PSU General Awareness"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 55.0, "~130 / 235", "Minimum sectional & aggregate baseline"),
                ExamCutoffTier("Written Shortlist Tier", 68.0, "~160 / 235", "Competitive call for DV & Interview"),
                ExamCutoffTier("Final Merit Safe Zone", 74.0, "~174 / 235", "Strong buffer heading into Personal Interview"),
                ExamCutoffTier("Top-1% Ranker Target", 82.0, "~192 / 235", "Elite CWC MT General command level")
            )
        ),
        ExamPreset(
            id = "exam_concor_hr",
            cohortKey = "CONCOR_HR_TRAINEE",
            organization = "CONCOR (Container Corp. of India)",
            postTitle = "Management Trainee (HR / P&A)",
            experienceBand = "0–1+ Yr Exp (MBA HR Full-Time)",
            patternSummary = "100 Qs | 100 Marks | 90m Unified | -0.25 Neg (50 HR + 50 Aptitude)",
            targetScore = "78 / 100",
            negativeMarking = 0.25,
            totalQuestions = 100,
            durationMinutes = 90,
            coreDomains = listOf(
                "Labour Codes & Legislation",
                "Industrial Relations & Disputes",
                "HRM & Strategic HR",
                "Organizational Behaviour & OD",
                "HRD, Training & Welfare",
                "Quant & Data Interpretation",
                "English & PSU General Awareness"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 60.0, "60 / 100", "Minimum CBT benchmark"),
                ExamCutoffTier("GD / PI Shortlist", 72.0, "72 / 100", "Typical shortlisted CBT cut-off"),
                ExamCutoffTier("Final Merit Safe Zone", 78.0, "78 / 100", "High-probability final offer score"),
                ExamCutoffTier("Top Ranker Target", 85.0, "85 / 100", "Top-decile HR & Aptitude accuracy")
            )
        ),
        ExamPreset(
            id = "exam_ntpc_et_hr",
            cohortKey = "NTPC_ET_HR",
            organization = "NTPC Limited",
            postTitle = "Executive Trainee / Officer (HR — E1)",
            experienceBand = "0–1+ Yr HR Exp (Full-Time)",
            patternSummary = "120 Qs | 120 Marks | 120m | -0.25 Neg (Subject HR + Executive Aptitude)",
            targetScore = "92 / 120",
            negativeMarking = 0.25,
            totalQuestions = 120,
            durationMinutes = 120,
            coreDomains = listOf(
                "Labour Codes & Legislation",
                "Industrial Relations & Disputes",
                "HRM & Strategic HR",
                "Organizational Behaviour & OD",
                "HRD, Training & Welfare"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 58.0, "70 / 120", "Minimum CBT threshold"),
                ExamCutoffTier("Interview Shortlist", 71.0, "85 / 120", "Shortlist zone for HR Panel"),
                ExamCutoffTier("Final Merit Safe Zone", 77.0, "92 / 120", "Strong Maharatna selection margin"),
                ExamCutoffTier("Top Ranker Target", 85.0, "102 / 120", "Top-tier Maharatna HR rank")
            )
        ),
        ExamPreset(
            id = "exam_aai_je_hr",
            cohortKey = "AAI_JE_HR",
            organization = "AAI (Airports Authority of India)",
            postTitle = "Junior Executive (HR — E1)",
            experienceBand = "0–1+ Yr Exp (Full-Time Regular)",
            patternSummary = "120 Qs | 120 Marks | 120m | No Negative Marking (60 HR + 60 Aptitude)",
            targetScore = "98 / 120",
            negativeMarking = 0.0,
            totalQuestions = 120,
            durationMinutes = 120,
            coreDomains = listOf(
                "HRM & Strategic HR",
                "Labour Codes & Legislation",
                "Organizational Behaviour & OD",
                "Quant & Data Interpretation",
                "Reasoning & Computer Aptitude",
                "English & PSU General Awareness"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 65.0, "78 / 120", "Baseline without negative marking"),
                ExamCutoffTier("Competitive Zone", 76.0, "91 / 120", "Close to UR shortlist zone"),
                ExamCutoffTier("Final Merit Safe Zone", 82.0, "98 / 120", "High-confidence merit selection"),
                ExamCutoffTier("Top Ranker Target", 89.0, "107 / 120", "All-India top rank benchmark")
            )
        ),
        ExamPreset(
            id = "exam_cil_mt_hr",
            cohortKey = "CIL_MT_HR",
            organization = "Coal India Limited (CIL)",
            postTitle = "Management Trainee (Personnel & HR — E2)",
            experienceBand = "0–1+ Yr Exp (PG HR Full-Time)",
            patternSummary = "200 Qs | 200 Marks | 180m | No Neg (100 GA/Apt + 100 Prof HR)",
            targetScore = "158 / 200",
            negativeMarking = 0.0,
            totalQuestions = 200,
            durationMinutes = 180,
            coreDomains = listOf(
                "Labour Codes & Legislation",
                "Industrial Relations & Disputes",
                "HRM & Strategic HR",
                "HRD, Training & Welfare",
                "English & PSU General Awareness"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 60.0, "120 / 200", "Paper I & II aggregate floor"),
                ExamCutoffTier("Shortlist Zone", 73.0, "146 / 200", "Merit call threshold"),
                ExamCutoffTier("Final Merit Safe Zone", 79.0, "158 / 200", "Safe CIL MT (P&HR) selection target"),
                ExamCutoffTier("Top Ranker Target", 86.0, "172 / 200", "Top-decile Maharatna rank")
            )
        ),
        ExamPreset(
            id = "exam_ibps_so_hr",
            cohortKey = "IBPS_SO_HR",
            organization = "IBPS (Public Sector Banks)",
            postTitle = "Specialist Officer — HR / Personnel Officer (Scale I)",
            experienceBand = "0–1+ Yr Exp (PG HR Full-Time)",
            patternSummary = "Mains 60 Qs | 60 Marks | 45m | -0.25 Neg (Pure Professional HR/IR)",
            targetScore = "44 / 60",
            negativeMarking = 0.25,
            totalQuestions = 60,
            durationMinutes = 45,
            coreDomains = listOf(
                "HRM & Strategic HR",
                "Labour Codes & Legislation",
                "Industrial Relations & Disputes",
                "Organizational Behaviour & OD",
                "HRD, Training & Welfare"
            ),
            cutoffTiers = listOf(
                ExamCutoffTier("Qualifying Floor", 50.0, "30 / 60", "Mains minimum qualifying zone"),
                ExamCutoffTier("Interview Call", 65.0, "39 / 60", "Competitive Mains shortlist"),
                ExamCutoffTier("Final Merit Safe Zone", 73.0, "44 / 60", "Strong Mains + Interview cushion"),
                ExamCutoffTier("Top Ranker Target", 82.0, "49 / 60", "Top bank preference score")
            )
        )
    )

    fun cutoffTiersForCohort(cohortKey: String, targetScoreHint: String): List<ExamCutoffTier> {
        examLockPresets.firstOrNull { it.cohortKey.equals(cohortKey, ignoreCase = true) }?.let {
            return it.cutoffTiers
        }
        return listOf(
            ExamCutoffTier("Qualifying Floor", 55.0, "55% Acc", "Baseline CBT passing accuracy"),
            ExamCutoffTier("Shortlist Zone", 68.0, "68% Acc", "Interview / DV shortlist benchmark"),
            ExamCutoffTier("Locked Exam Target", 76.0, targetScoreHint.ifBlank { "76% Acc" }, "Your locked PSU exam merit goal"),
            ExamCutoffTier("Top-1% Ranker", 85.0, "85%+ Acc", "Elite zero-leak command level")
        )
    }
}
