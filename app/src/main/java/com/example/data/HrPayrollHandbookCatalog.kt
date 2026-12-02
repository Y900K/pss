package com.example.data

/**
 * Modular, per-topic representation of the 30-page "HR, Payroll & Labour Law Handbook
 * (Updated 2 November 2026)" split cleanly into 5 Parts and 16 self-contained topic pages.
 *
 * Each chapter opens as its own focused screen in VisualLessonReader with Previous/Next
 * chapter stepping rather than dumping all 30 pages onto a single scrolling screen.
 */
enum class HandbookPart(
    val code: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String
) {
    PART_A_PEOPLE_HIRING(
        code = "PART_A",
        title = "Part A · People & Hiring (Sections 01–03)",
        shortTitle = "A · People",
        subtitle = "HRM overview, TA & recruitment, employee lifecycle & leave"
    ),
    PART_B_PAY_TAX(
        code = "PART_B",
        title = "Part B · Pay & Tax (Sections 04–05)",
        shortTitle = "B · Pay & Tax",
        subtitle = "CTC, monthly payroll cycle, Income-tax Act 2025 & TDS"
    ),
    PART_C_COMPLIANCE_LAW(
        code = "PART_C",
        title = "Part C · Compliance & Law (Sections 06–10)",
        shortTitle = "C · Law & Billing",
        subtitle = "PF ₹25k, Codes, DPDP, Forms, Staffing/NAPS & Worked F&F"
    ),
    PART_D_PERFORMANCE_IR(
        code = "PART_D",
        title = "Part D · Performance & Relations (Sections 11–14)",
        shortTitle = "D · Perf & IR",
        subtitle = "9-Box, Engagement/eNPS, 70-20-10 L&D & IR Conflict Ladder"
    ),
    PART_E_REFERENCE_REVISION(
        code = "PART_E",
        title = "Part E · Reference & Revision (Sections 15–16)",
        shortTitle = "E · Toolkit",
        subtitle = "Glossary, 10 Nov-2026 corrections, 23 formulas & 12 HR Q&As"
    )
}

data class HandbookChapter(
    val sectionNumber: Int,
    val id: String,
    val part: HandbookPart,
    val title: String,
    val subtitle: String,
    val pageRange: String,
    val estimatedMinutes: Int,
    val whatIsNewTags: List<String> = emptyList(),
    val syllabusDomain: String,
    val lesson: VisualLesson
) {
    /**
     * Builds a lightweight SyllabusTopic projection so each chapter renders inside
     * the full VisualLessonReader (StructuredStudyText, A-/A/A+, Diagrams, Tables,
     * Flashcards, and Instant MCQs) as its own dedicated topic page.
     */
    fun toSyllabusTopic(isRead: Boolean = false): SyllabusTopic = SyllabusTopic(
        id = id,
        domain = part.title,
        title = title,
        examTag = "HANDBOOK",
        weightageTag = if (whatIsNewTags.isNotEmpty()) "NOV 2026" else "CORE",
        status = if (isRead) TopicStatus.COVERED.code else TopicStatus.NOT_STARTED.code,
        confidence = if (isRead) 4L else 3L
    )
}

data class HandbookAdjacentNav(
    val chapter: HandbookChapter,
    val totalChapters: Int,
    val previousChapter: HandbookChapter?,
    val nextChapter: HandbookChapter?
)

object HrPayrollHandbookCatalog {

    const val EDITION_TITLE: String = "HR, Payroll & Labour Law Handbook"
    const val EDITION_DATE: String = "Updated 2 November 2026 • Pages 1–30"

    val whatsNewBullets: List<String> = listOf(
        "Four Labour Codes: In force since 21 Nov 2025 (final central rules notified 8–9 May 2026); PF/EPS/EDLI ceiling ₹25,000 from 17 Sep 2026 (ESIC stays ₹21,000).",
        "Income-tax Act 2025 (from 1 Apr 2026): Form 16 → Form 130, Form 24Q → Form 138, Form 12BB → Form 124, TDS u/s 192 → Sec 392, Rebate u/s 87A → Sec 157.",
        "DPDP Rules 2025: Employer = Data Fiduciary, Employee = Data Principal; core data-protection duties start 13 May 2027 (fines up to ₹250 Cr).",
        "16 Modular Pages + Audit Corrections: Includes worked F&F (₹60,765), off-roll invoice (₹31,011.20), SMART 'Relevant' & Accommodating fixes, 23 formulas & 12 HR Q&As."
    )

    val chapters: List<HandbookChapter> =
        (HandbookPartsABCatalog.chapters + HandbookPartsCDECatalog.chapters)
            .sortedBy { it.sectionNumber }

    private val chapterById: Map<String, HandbookChapter> = chapters.associateBy { it.id }

    fun findChapter(chapterId: String?): HandbookChapter? = chapterId?.let { chapterById[it] }

    fun chaptersForPart(part: HandbookPart): List<HandbookChapter> =
        chapters.filter { it.part == part }

    fun adjacentNavFor(chapterId: String): HandbookAdjacentNav? {
        val index = chapters.indexOfFirst { it.id == chapterId }
        if (index < 0) return null
        return HandbookAdjacentNav(
            chapter = chapters[index],
            totalChapters = chapters.size,
            previousChapter = chapters.getOrNull(index - 1),
            nextChapter = chapters.getOrNull(index + 1)
        )
    }
}
