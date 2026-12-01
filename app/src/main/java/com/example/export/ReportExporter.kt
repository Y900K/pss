package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.AnalyticsDashboardState
import com.example.data.AppliedExam
import com.example.data.DateUtil
import com.example.data.GamificationEngine
import com.example.data.MockTestRecord
import com.example.data.SyllabusTopic
import com.example.data.TopicStatus
import com.example.data.UserProfile
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object ReportExporter {

    private fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun exportCsvAndShare(
        context: Context,
        profile: UserProfile,
        mocks: List<MockTestRecord>,
        topics: List<SyllabusTopic>,
        appliedExams: List<AppliedExam>
    ): Result<String> {
        return try {
            val fileName = "PSU_Pulse_Analytics_${DateUtil.todayKey()}.csv"
            val file = File(exportDir(context), fileName)
            val levelStatus = GamificationEngine.computeLevel(profile.totalXp)
            val sb = StringBuilder()

            sb.appendLine("# PSU PULSE - PERSONAL EXAM ANALYTICS & PROGRESS EXPORT")
            sb.appendLine(
                "Candidate,${csvEsc(profile.fullName)},Discipline,${csvEsc(profile.discipline)},Experience,${csvEsc(profile.experienceYears)},Locked Exam,${csvEsc(profile.lockedExamTitle)},Streak,${profile.currentStreak} days,XP,${profile.totalXp},Level,${levelStatus.level} (${csvEsc(levelStatus.rankTitle)}),Badges,${profile.earnedBadges.size}"
            )
            sb.appendLine()

            sb.appendLine("## MOCK TEST HISTORY")
            sb.appendLine("Date,Week,Title,Blueprint,Domain,Total Qs,Correct,Wrong,Skipped,Negative Penalty,Net Score,Accuracy %,Duration (s),Weak Topics,Notes")
            mocks.forEach { m ->
                sb.appendLine(
                    listOf(
                        csvEsc(m.dateKey),
                        csvEsc(m.weekKey),
                        csvEsc(m.title),
                        csvEsc(m.examBlueprint),
                        csvEsc(m.domain),
                        m.totalQuestions.toString(),
                        m.correctCount.toString(),
                        m.wrongCount.toString(),
                        m.skippedCount.toString(),
                        String.format(Locale.US, "%.2f", m.negativePenalty),
                        String.format(Locale.US, "%.2f", m.netScore),
                        String.format(Locale.US, "%.1f", m.accuracyPercent),
                        m.durationSeconds.toString(),
                        csvEsc(m.weakTopics.joinToString("; ")),
                        csvEsc(m.notes)
                    ).joinToString(",")
                )
            }

            sb.appendLine()
            sb.appendLine("## SYLLABUS COVERAGE")
            sb.appendLine("Domain,Topic,Exam Tag,Status,Confidence (1-5),Revisions,Last Studied")
            topics.forEach { t ->
                sb.appendLine(
                    listOf(
                        csvEsc(t.domain),
                        csvEsc(t.title),
                        csvEsc(t.examTag),
                        csvEsc(t.status),
                        t.confidence.toString(),
                        t.revisionCount.toString(),
                        csvEsc(t.lastStudiedDate)
                    ).joinToString(",")
                )
            }

            sb.appendLine()
            sb.appendLine("## APPLIED & LOCKED PSU EXAMS")
            sb.appendLine("Locked,Organization,Post Title,Exam Date,Stage,Target Score,Pattern Summary,Application Ref")
            appliedExams.forEach { e ->
                sb.appendLine(
                    listOf(
                        if (e.locked) "LOCKED" else "TRACKED",
                        csvEsc(e.organization),
                        csvEsc(e.postTitle),
                        csvEsc(e.examDate),
                        csvEsc(e.stage),
                        csvEsc(e.targetScore),
                        csvEsc(e.patternSummary),
                        csvEsc(e.applicationRef)
                    ).joinToString(",")
                )
            }

            file.writeText(sb.toString())
            shareFile(context, file, "text/csv", "Share PSU Pulse CSV Analytics")
            Result.success(fileName)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportPdfAndShare(
        context: Context,
        profile: UserProfile,
        mocks: List<MockTestRecord>,
        topics: List<SyllabusTopic>,
        appliedExams: List<AppliedExam>,
        analytics: AnalyticsDashboardState,
        trendReportText: String
    ): Result<String> {
        return try {
            val fileName = "PSU_Pulse_Progress_Report_${DateUtil.todayKey()}.pdf"
            val file = File(exportDir(context), fileName)
            val levelStatus = GamificationEngine.computeLevel(profile.totalXp)

            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 40f
            val contentWidth = pageWidth - margin * 2

            var pageNumber = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = 44f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E1B4B")
                textSize = 19f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 10f
            }
            val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4338CA")
                textSize = 12.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 9.8f
            }
            val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 9.8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 8.8f
            }
            val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EEF2FF")
                style = Paint.Style.FILL
            }
            val barTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0")
                style = Paint.Style.FILL
            }
            val barFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4338CA")
                style = Paint.Style.FILL
            }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 0.8f
            }

            fun ensureSpace(needed: Float) {
                if (y + needed > pageHeight - 48f) {
                    doc.finishPage(page)
                    pageNumber++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 44f
                }
            }

            fun drawWrappedText(text: String, paint: Paint, maxWidth: Float, lineHeight: Float) {
                text.split("\n").forEach { paragraph ->
                    if (paragraph.isBlank()) {
                        y += lineHeight * 0.5f
                        return@forEach
                    }
                    val words = paragraph.split(" ")
                    var line = ""
                    for (word in words) {
                        val candidate = if (line.isEmpty()) word else "$line $word"
                        if (paint.measureText(candidate) <= maxWidth) {
                            line = candidate
                        } else {
                            ensureSpace(lineHeight)
                            canvas.drawText(line, margin, y, paint)
                            y += lineHeight
                            line = word
                        }
                    }
                    if (line.isNotEmpty()) {
                        ensureSpace(lineHeight)
                        canvas.drawText(line, margin, y, paint)
                        y += lineHeight
                    }
                }
            }

            // Header Banner
            canvas.drawRoundRect(RectF(margin, y - 14f, pageWidth - margin, y + 60f), 10f, 10f, cardFillPaint)
            canvas.drawText("PSU PULSE — EXECUTIVE PROGRESS REPORT", margin + 14f, y + 10f, titlePaint)
            canvas.drawText(
                "${profile.fullName}  •  ${profile.discipline}  •  Lvl ${levelStatus.level} ${levelStatus.rankTitle} (${profile.totalXp} XP)",
                margin + 14f,
                y + 27f,
                boldBodyPaint
            )
            canvas.drawText(
                "Locked Exam: ${profile.lockedExamTitle.take(66)}  |  ${DateUtil.todayKey()}",
                margin + 14f,
                y + 44f,
                subTitlePaint
            )
            y += 78f

            // KPI & Historical Self-Comparison Snapshot
            val coveredCount = topics.count { it.status == TopicStatus.COVERED.code }
            val revisionCount = topics.count { it.status == TopicStatus.NEEDS_REVISION.code }

            canvas.drawText("1. READINESS, GAMIFICATION & HISTORICAL SELF-COMPARISON", margin, y, headingPaint)
            y += 16f
            canvas.drawText(
                "Streak: ${profile.currentStreak}d (Best ${profile.longestStreak}d)  |  XP: ${profile.totalXp}  |  Badges: ${profile.earnedBadges.size}/${GamificationEngine.allBadges.size}  |  Mocks: ${mocks.size}",
                margin,
                y,
                boldBodyPaint
            )
            y += 15f
            canvas.drawText(
                "Avg Acc: ${String.format(Locale.US, "%.1f", analytics.overallAvgAccuracy)}%  |  Best Acc: ${String.format(Locale.US, "%.1f", analytics.historical.personalBestAccuracy)}%  |  Syllabus: $coveredCount/${topics.size}  |  Weak Rev: $revisionCount  |  Neg Loss: -${String.format(Locale.US, "%.2f", analytics.totalNegativeLoss)}",
                margin,
                y,
                bodyPaint
            )
            y += 15f
            if (analytics.historical.hasComparison) {
                val sign = if (analytics.historical.accuracyDelta >= 0) "+" else ""
                canvas.drawText(
                    "Historical Delta (${analytics.historical.comparisonLabel}): ${String.format(Locale.US, "%.1f", analytics.historical.earlierAvgAccuracy)}% -> ${String.format(Locale.US, "%.1f", analytics.historical.recentAvgAccuracy)}% (${sign}${String.format(Locale.US, "%.1f", analytics.historical.accuracyDelta)}%)",
                    margin,
                    y,
                    boldBodyPaint
                )
                y += 15f
            }
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 20f

            // Strengths & Weaknesses Matrix
            ensureSpace(54f)
            canvas.drawText("2. STRENGTHS VS. WEAKNESSES MATRIX", margin, y, headingPaint)
            y += 16f
            val strengthsStr = analytics.strengths.joinToString(", ") { "${it.domain} (${String.format(Locale.US, "%.0f", it.avgAccuracy)}%)" }.ifBlank { "None yet (score ≥75% in a domain)" }
            val weaknessesStr = analytics.weaknesses.joinToString(", ") { "${it.domain} (${String.format(Locale.US, "%.0f", it.avgAccuracy)}%)" }.ifBlank { "No critical weak domains flagged" }
            drawWrappedText("Strengths (≥75%): $strengthsStr", bodyPaint, contentWidth, 13f)
            drawWrappedText("Priority Weaknesses (<55%): $weaknessesStr", bodyPaint, contentWidth, 13f)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 20f

            // Applied & Locked Exams Section
            ensureSpace(50f)
            canvas.drawText("3. LOCKED & TRACKED PSU EXAMS", margin, y, headingPaint)
            y += 16f
            appliedExams.forEach { exam ->
                ensureSpace(32f)
                val lockTag = if (exam.locked) "[LOCKED] " else ""
                canvas.drawText("$lockTag${exam.organization} — ${exam.postTitle} [${exam.stage}]", margin, y, boldBodyPaint)
                y += 13f
                canvas.drawText(
                    "Date: ${exam.examDate.ifBlank { "TBA" }}  |  Target: ${exam.targetScore.ifBlank { "-" }}  |  ${exam.patternSummary}",
                    margin + 8f,
                    y,
                    mutedPaint
                )
                y += 16f
            }
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 20f

            // Subject Mastery Bars
            ensureSpace(60f)
            canvas.drawText("4. SUBJECT-WISE ACCURACY & IMPROVEMENT TRENDS", margin, y, headingPaint)
            y += 18f
            if (analytics.domainSummaries.isEmpty()) {
                canvas.drawText("Complete CBT drills or log external mocks to populate subject bars.", margin, y, mutedPaint)
                y += 18f
            } else {
                analytics.domainSummaries.forEach { ds ->
                    ensureSpace(32f)
                    val deltaStr = if (ds.mockCount > 1) {
                        val sign = if (ds.deltaAccuracy >= 0) "+" else ""
                        "  (Δ ${sign}${String.format(Locale.US, "%.1f", ds.deltaAccuracy)}%)"
                    } else ""
                    canvas.drawText(
                        "${ds.domain} — Avg ${String.format(Locale.US, "%.1f", ds.avgAccuracy)}% (${ds.mockCount} tests)$deltaStr",
                        margin,
                        y,
                        boldBodyPaint
                    )
                    y += 6f
                    val barW = contentWidth * 0.72f
                    canvas.drawRoundRect(RectF(margin, y, margin + barW, y + 7f), 3.5f, 3.5f, barTrackPaint)
                    val fillW = (barW * (ds.avgAccuracy / 100.0).toFloat()).coerceIn(4f, barW)
                    barFillPaint.color = when {
                        ds.avgAccuracy >= 75.0 -> Color.parseColor("#059669")
                        ds.avgAccuracy >= 55.0 -> Color.parseColor("#4338CA")
                        else -> Color.parseColor("#DC2626")
                    }
                    canvas.drawRoundRect(RectF(margin, y, margin + fillW, y + 7f), 3.5f, 3.5f, barFillPaint)
                    y += 20f
                }
            }
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 20f

            // AI Improvement Trend Summary
            ensureSpace(50f)
            canvas.drawText("5. DUAL-AI IMPROVEMENT TREND & INTERVIEW COACHING", margin, y, headingPaint)
            y += 16f
            val reportBody = trendReportText.ifBlank {
                "Generate an AI Improvement Trend Report from the Analytics tab to include personalized weak-area remediation and PSU HR interview coaching in your next PDF export."
            }
            drawWrappedText(reportBody, bodyPaint, contentWidth, 14f)

            doc.finishPage(page)
            FileOutputStream(file).use { out -> doc.writeTo(out) }
            doc.close()

            shareFile(context, file, "application/pdf", "Share PSU Pulse PDF Report")
            Result.success(fileName)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun csvEsc(raw: String): String {
        val clean = raw.replace("\r\n", " ").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else clean
    }
}
