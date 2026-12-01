package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class JobAlertFilter(val code: String, val label: String) {
    ALL("ALL", "All Alerts"),
    OPEN_NOW("OPEN_NOW", "Open Now"),
    CLOSING_SOON("CLOSING_SOON", "Closing Soon"),
    REMINDERS("REMINDERS", "My Reminders")
}

enum class JobReminderPreset(val code: String, val label: String, val shortTag: String) {
    INSTANT_AND_24H("INSTANT_24H", "Alert Now + 24h Before Deadline", "24h Before"),
    TOMORROW_MORNING("TOMORROW_9AM", "Tomorrow at 9:00 AM", "Tomorrow 9 AM"),
    THREE_DAYS_BEFORE("THREE_DAYS", "3 Days Before Application Closes", "3 Days Before")
}

data class PsuJobNotification(
    val id: String,
    val organization: String,
    val shortOrg: String,
    val psuCategory: String, // "Maharatna", "Navratna", "Miniratna-I", "Custom PSU"
    val roleTitle: String,
    val vacanciesLabel: String,
    val payScale: String,
    val deadlineDate: String,
    val daysUntilDeadline: Int,
    val statusTag: String, // "OPEN NOW", "CLOSING SOON", "UPCOMING"
    val experienceRequired: String,
    val portalHint: String,
    val syllabusOverlap: String,
    val postedAgoLabel: String,
    val advtRef: String,
    val isCustom: Boolean = false
) {
    fun toJobOpeningAlert(): JobOpeningAlert = JobOpeningAlert(
        organization = organization,
        roleTitle = roleTitle,
        experienceRequired = experienceRequired,
        portalHint = portalHint,
        syllabusOverlap = syllabusOverlap
    )
}

data class CustomJobAlert(
    val id: String = "",
    val organization: String = "",
    val shortOrg: String = "",
    val psuCategory: String = "Maharatna",
    val roleTitle: String = "",
    val vacanciesLabel: String = "Check Advt.",
    val payScale: String = "₹50,000–₹1,60,000 (E1)",
    val deadlineDate: String = DateUtil.defaultUpcomingDate(15),
    val experienceRequired: String = "0–1+ Yr Full-Time PG/MBA HR",
    val portalHint: String = "",
    val syllabusOverlap: String = "Core HR · 4 Labour Codes · Aptitude",
    val advtRef: String = "OWNER-CUSTOM",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class JobAlertReminder(
    val alertId: String,
    val organization: String,
    val roleTitle: String,
    val deadlineDate: String,
    val remindAtMillis: Long,
    val reminderLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

object PsuJobAlertEngine {

    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L

    /**
     * Computes a deterministic cycle-anchored closing date (`YYYY-MM-DD`) and `daysUntilDeadline`
     * for a given [referenceDateKey] so each curated PSU notification maintains a stable closing
     * calendar date that counts down naturally day-by-day (and rolls to the next cycle once closed).
     */
    fun anchoredCycleDeadline(
        cycleAnchorOffsetDays: Int,
        cycleLengthDays: Int = 30,
        referenceDateKey: String = DateUtil.todayKey()
    ): Pair<String, Int> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val refCal = Calendar.getInstance().apply {
            val parsed = runCatching { fmt.parse(referenceDateKey) }.getOrNull()
            if (parsed != null) time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epochDay = (refCal.timeInMillis / ONE_DAY_MS).toInt()
        val safeCycle = cycleLengthDays.coerceAtLeast(7)
        val mod = ((cycleAnchorOffsetDays - epochDay) % safeCycle + safeCycle) % safeCycle
        val daysLeft = if (mod == 0) safeCycle else mod

        val targetCal = (refCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, daysLeft)
        }
        return fmt.format(targetCal.time) to daysLeft
    }

    private fun statusTagForDays(daysLeft: Int): String = when {
        daysLeft <= 7 -> "CLOSING SOON"
        daysLeft <= 24 -> "OPEN NOW"
        else -> "UPCOMING"
    }

    /**
     * Generates a curated feed of latest PSU HR recruitment notifications (0-1+ Yr full-time
     * executive / management trainee cadres) with anchored calendar deadlines that count down day-by-day.
     */
    fun latestPsuHrNotifications(referenceDateKey: String = DateUtil.todayKey()): List<PsuJobNotification> {
        val (bhelDate, bhelDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 10, cycleLengthDays = 30, referenceDateKey = referenceDateKey)
        val (cwcDate, cwcDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 18, cycleLengthDays = 30, referenceDateKey = referenceDateKey)
        val (ntpcDate, ntpcDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 15, cycleLengthDays = 30, referenceDateKey = referenceDateKey)
        val (concorDate, concorDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 8, cycleLengthDays = 30, referenceDateKey = referenceDateKey)
        val (cilDate, cilDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 23, cycleLengthDays = 30, referenceDateKey = referenceDateKey)
        val (aaiDate, aaiDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 26, cycleLengthDays = 30, referenceDateKey = referenceDateKey)
        val (ongcDate, ongcDays) = anchoredCycleDeadline(cycleAnchorOffsetDays = 2, cycleLengthDays = 30, referenceDateKey = referenceDateKey)

        val raw = listOf(
            PsuJobNotification(
                id = "psu_alert_bhel_et_hr_2026",
                organization = "Bharat Heavy Electricals Limited (BHEL)",
                shortOrg = "BHEL",
                psuCategory = "Maharatna",
                roleTitle = "Executive Trainee (HR) — Recruitment 2026–27",
                vacanciesLabel = "35 HR Posts",
                payScale = "₹60,000–₹1,80,000 (E1)",
                deadlineDate = bhelDate,
                daysUntilDeadline = bhelDays,
                statusTag = statusTagForDays(bhelDays),
                experienceRequired = "0–1+ Yr Exp (PG/MBA HR Regular Full-Time)",
                portalHint = "careers.bhel.in",
                syllabusOverlap = "240Q/150m CBT (120 HR/NET-55 + 50 Reas/Num + 50 Eng + 20 GK)",
                postedAgoLabel = "Active Cycle",
                advtRef = "BHEL/ET-HR/2026-01"
            ),
            PsuJobNotification(
                id = "psu_alert_cwc_mt_gen_2026",
                organization = "Central Warehousing Corporation (CWC)",
                shortOrg = "CWC",
                psuCategory = "Navratna",
                roleTitle = "Management Trainee (General / HR — PG Level)",
                vacanciesLabel = "40 Posts",
                payScale = "₹40,000–₹1,40,000 (E1)",
                deadlineDate = cwcDate,
                daysUntilDeadline = cwcDays,
                statusTag = statusTagForDays(cwcDays),
                experienceRequired = "0–1+ Yr Exp (MBA / PG Regular Full-Time)",
                portalHint = "cewacor.nic.in → Careers",
                syllabusOverlap = "HR/IR + Marketing + Warehousing/SCM + DI & Reasoning",
                postedAgoLabel = "Active Cycle",
                advtRef = "CWC/MT-GEN/2026-04"
            ),
            PsuJobNotification(
                id = "psu_alert_ntpc_et_hr_2026",
                organization = "NTPC Limited",
                shortOrg = "NTPC",
                psuCategory = "Maharatna",
                roleTitle = "Executive Trainee / Assistant Officer (HR — E1)",
                vacanciesLabel = "30 HR Posts",
                payScale = "₹50,000–₹1,60,000 (E1)",
                deadlineDate = ntpcDate,
                daysUntilDeadline = ntpcDays,
                statusTag = statusTagForDays(ntpcDays),
                experienceRequired = "0–1+ Yr HR Exp (Regular Full-Time PG)",
                portalHint = "careers.ntpc.co.in",
                syllabusOverlap = "UGC-NET Code 55 · 4 Labour Codes · OB, OD & IR",
                postedAgoLabel = "Active Cycle",
                advtRef = "NTPC/ET-HR/2026-12"
            ),
            PsuJobNotification(
                id = "psu_alert_concor_hr_2026",
                organization = "Container Corporation of India (CONCOR)",
                shortOrg = "CONCOR",
                psuCategory = "Navratna",
                roleTitle = "Management Trainee (HR / P&A — Regular Cadre)",
                vacanciesLabel = "18 HR Posts",
                payScale = "₹40,000–₹1,40,000 (E1)",
                deadlineDate = concorDate,
                daysUntilDeadline = concorDays,
                statusTag = statusTagForDays(concorDays),
                experienceRequired = "Fresher to 1+ Yr HR Exp (Full-Time MBA HR)",
                portalHint = "concorindia.co.in → Recruitment",
                syllabusOverlap = "50% Core HR & 4 Labour Codes + 50% Aptitude",
                postedAgoLabel = "Active Cycle",
                advtRef = "CONCOR/MT-PA/2026-02"
            ),
            PsuJobNotification(
                id = "psu_alert_cil_mt_hr_2026",
                organization = "Coal India Limited (CIL)",
                shortOrg = "Coal India",
                psuCategory = "Maharatna",
                roleTitle = "Management Trainee (Personnel & HR — E2)",
                vacanciesLabel = "52 HR Posts",
                payScale = "₹50,000–₹1,60,000 (E2)",
                deadlineDate = cilDate,
                daysUntilDeadline = cilDays,
                statusTag = statusTagForDays(cilDays),
                experienceRequired = "0–1+ Yr Exp (PG Degree/Diploma in HR/IR)",
                portalHint = "coalindia.in → Career with CIL",
                syllabusOverlap = "200Q No Neg: 100 Prof HR/IR/Labour Welfare + 100 GA/Aptitude",
                postedAgoLabel = "Active Cycle",
                advtRef = "CIL/MT-PHR/2026-07"
            ),
            PsuJobNotification(
                id = "psu_alert_aai_je_hr_2026",
                organization = "Airports Authority of India (AAI)",
                shortOrg = "AAI",
                psuCategory = "Miniratna-I",
                roleTitle = "Junior Executive (Human Resources — E1)",
                vacanciesLabel = "24 HR Posts",
                payScale = "₹40,000–₹1,40,000 (E1)",
                deadlineDate = aaiDate,
                daysUntilDeadline = aaiDays,
                statusTag = statusTagForDays(aaiDays),
                experienceRequired = "0–1+ Yr Exp (MBA HR Full-Time)",
                portalHint = "aai.aero → Careers",
                syllabusOverlap = "120Q No Neg: 60 HR Core/IR/OB + 60 Quant, Reasoning & English",
                postedAgoLabel = "Active Cycle",
                advtRef = "AAI/JE-HR/03/2026"
            ),
            PsuJobNotification(
                id = "psu_alert_ongc_hr_2026",
                organization = "ONGC Limited",
                shortOrg = "ONGC",
                psuCategory = "Maharatna",
                roleTitle = "HR Executive (E1 Entry Cadre — Regular)",
                vacanciesLabel = "26 HR Posts",
                payScale = "₹60,000–₹1,80,000 (E1)",
                deadlineDate = ongcDate,
                daysUntilDeadline = ongcDays,
                statusTag = statusTagForDays(ongcDays),
                experienceRequired = "Fresher / Up to 1+ Yr Post-PG HR Exp",
                portalHint = "ongcindia.com → Recruitment Notices",
                syllabusOverlap = "HRM, Labour Legislation, Compensation, Training & Aptitude",
                postedAgoLabel = "Active Cycle",
                advtRef = "ONGC/E1-HR/2026-09"
            )
        )
        return raw.filter { OpportunityEligibilityFilter.isEligible(it.toJobOpeningAlert()) }
    }

    fun filterNotifications(
        notifications: List<PsuJobNotification>,
        remindedIds: Set<String>,
        filter: JobAlertFilter
    ): List<PsuJobNotification> {
        return when (filter) {
            JobAlertFilter.ALL -> notifications
            JobAlertFilter.OPEN_NOW -> notifications.filter {
                it.statusTag == "OPEN NOW" || it.statusTag == "CLOSING SOON"
            }
            JobAlertFilter.CLOSING_SOON -> notifications.filter {
                it.statusTag == "CLOSING SOON" || it.daysUntilDeadline <= 7
            }
            JobAlertFilter.REMINDERS -> notifications.filter { it.id in remindedIds }
        }
    }

    /**
     * Computes a safe future trigger timestamp (epoch ms) for the selected reminder preset.
     */
    fun computeTriggerMillis(
        preset: JobReminderPreset,
        deadlineDate: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val oneHour = 60L * 60L * 1000L
        val oneDay = 24L * oneHour
        val deadlineMillis = parseDateStartMillis(deadlineDate) ?: (nowMillis + 7L * oneDay)

        val candidate = when (preset) {
            JobReminderPreset.INSTANT_AND_24H -> deadlineMillis - oneDay
            JobReminderPreset.THREE_DAYS_BEFORE -> deadlineMillis - (3L * oneDay)
            JobReminderPreset.TOMORROW_MORNING -> {
                Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 9)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            }
        }
        // Always ensure scheduled alarm is at least 15 minutes in the future
        return maxOf(candidate, nowMillis + (15L * 60L * 1000L))
    }

    private fun parseDateStartMillis(dateKey: String): Long? {
        if (dateKey.isBlank()) return null
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = fmt.parse(dateKey) ?: return null
            Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Validates owner-entered custom PSU HR job alert inputs safely:
     * - Enforces non-blank organization & role title with bounded lengths.
     * - Enforces YYYY-MM-DD deadline format.
     * - Blocks unsafe URL schemes (javascript:, data:, file:, intent:) in portalHint.
     */
    fun validateAndBuildCustomAlert(
        existingId: String = "",
        organization: String,
        psuCategory: String,
        roleTitle: String,
        vacanciesLabel: String,
        payScale: String,
        deadlineDate: String,
        portalHint: String,
        syllabusOverlap: String,
        advtRef: String
    ): Result<CustomJobAlert> {
        val cleanOrg = organization.trim()
        val cleanRole = roleTitle.trim()
        val cleanDeadline = deadlineDate.trim()
        val cleanPortal = portalHint.trim()

        if (cleanOrg.length < 2 || cleanOrg.length > 90) {
            return Result.failure(IllegalArgumentException("Enter a valid PSU / Organization name (2–90 characters)."))
        }
        if (cleanRole.length < 3 || cleanRole.length > 120) {
            return Result.failure(IllegalArgumentException("Enter a valid HR post / role title (3–120 characters)."))
        }
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(cleanDeadline) || parseDateStartMillis(cleanDeadline) == null) {
            return Result.failure(IllegalArgumentException("Use YYYY-MM-DD format for closing date (e.g., 2026-12-15)."))
        }
        if (cleanPortal.isNotBlank()) {
            val lower = cleanPortal.lowercase(Locale.US)
            val blockedScheme = lower.startsWith("javascript:") ||
                lower.startsWith("data:") ||
                lower.startsWith("file:") ||
                lower.startsWith("content:") ||
                lower.startsWith("intent:")
            if (blockedScheme) {
                return Result.failure(IllegalArgumentException("Portal link must be a safe website domain or https:// URL."))
            }
            if (cleanPortal.contains("://") && !lower.startsWith("https://") && !lower.startsWith("http://")) {
                return Result.failure(IllegalArgumentException("Portal link must use https:// or a clean domain name."))
            }
        }

        val now = System.currentTimeMillis()
        val safeId = existingId.trim().ifBlank {
            "custom_alert_${DateUtil.slugify(cleanOrg).take(18)}_${now.toString().takeLast(6)}"
        }
        val shortName = cleanOrg
            .substringAfter("(", "")
            .substringBefore(")", "")
            .trim()
            .ifBlank { cleanOrg.split(" ").firstOrNull().orEmpty().take(12) }
            .ifBlank { "PSU" }

        val safeCategory = psuCategory.trim().take(24).ifBlank { "Custom PSU" }

        return Result.success(
            CustomJobAlert(
                id = safeId,
                organization = cleanOrg,
                shortOrg = shortName,
                psuCategory = safeCategory,
                roleTitle = cleanRole,
                vacanciesLabel = vacanciesLabel.trim().take(36).ifBlank { "Check Advt." },
                payScale = payScale.trim().take(48).ifBlank { "IDA E1 / E2" },
                deadlineDate = cleanDeadline,
                experienceRequired = "0–1+ Yr Full-Time PG/MBA HR",
                portalHint = cleanPortal.take(120).ifBlank { "Official PSU Careers Portal" },
                syllabusOverlap = syllabusOverlap.trim().take(160).ifBlank { "Core HR · 4 Labour Codes · Aptitude" },
                advtRef = advtRef.trim().take(48).ifBlank { "CUSTOM-${cleanDeadline.take(7)}" },
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    /**
     * Merges owner-created Custom PSU HR Alerts with curated notifications and dynamically
     * recomputes daysUntilDeadline and urgency status tags for the current calendar date.
     */
    fun mergeCuratedAndCustom(
        curated: List<PsuJobNotification>,
        customAlerts: List<CustomJobAlert>
    ): List<PsuJobNotification> {
        val mappedCustom = customAlerts.map { c ->
            val daysLeft = (DateUtil.daysUntil(c.deadlineDate) ?: 10).coerceAtLeast(0)
            val status = when {
                daysLeft <= 7 -> "CLOSING SOON"
                daysLeft <= 24 -> "OPEN NOW"
                else -> "UPCOMING"
            }
            PsuJobNotification(
                id = c.id,
                organization = c.organization,
                shortOrg = c.shortOrg,
                psuCategory = c.psuCategory,
                roleTitle = c.roleTitle,
                vacanciesLabel = c.vacanciesLabel,
                payScale = c.payScale,
                deadlineDate = c.deadlineDate,
                daysUntilDeadline = daysLeft,
                statusTag = status,
                experienceRequired = c.experienceRequired,
                portalHint = c.portalHint,
                syllabusOverlap = c.syllabusOverlap,
                postedAgoLabel = "Saved by You",
                advtRef = c.advtRef,
                isCustom = true
            )
        }
        val refreshedCurated = curated.map { item ->
            val daysLeft = (DateUtil.daysUntil(item.deadlineDate) ?: item.daysUntilDeadline).coerceAtLeast(0)
            val status = when {
                daysLeft <= 7 -> "CLOSING SOON"
                daysLeft <= 24 -> "OPEN NOW"
                else -> "UPCOMING"
            }
            item.copy(daysUntilDeadline = daysLeft, statusTag = status, isCustom = false)
        }
        return (mappedCustom + refreshedCurated).sortedWith(
            compareByDescending<PsuJobNotification> { it.isCustom }
                .thenBy { it.daysUntilDeadline }
        )
    }
}
