package com.example.data

enum class ReadingScale(
    val shortLabel: String,
    val bodySp: Float,
    val lineHeightSp: Float
) {
    COMPACT("A-", 13.5f, 21f),
    STANDARD("A", 15f, 23.5f),
    LARGE("A+", 17f, 26.5f)
}

sealed interface StudyBlock {
    data class NumberedSection(
        val number: String,
        val title: String,
        val body: String
    ) : StudyBlock

    data class BulletItem(
        val leadIn: String?,
        val body: String
    ) : StudyBlock

    data class StepItem(
        val stepLabel: String,
        val title: String?,
        val body: String
    ) : StudyBlock

    data class CalloutItem(
        val tag: String,
        val body: String
    ) : StudyBlock

    data class Paragraph(
        val body: String
    ) : StudyBlock
}

/**
 * Deterministic client-side parser that transforms raw preloaded, cached Room, or AI-generated
 * study text into structured headings, hanging-indent bullets with bold lead-ins, step cards,
 * and statutory callouts without altering database schemas.
 */
object StructuredStudyParser {

    private val inlineNumberRegex = Regex("""([.!?)\]])\s+(?=\d+\.\s+[A-Z])""")
    private val inlineBulletRegex = Regex("""(?<!\n)\s+(?=•\s+)""")
    private val inlineStepRegex = Regex("""(?<!\n)\s+(?=Step\s+\d+\s*[:\-→])""", RegexOption.IGNORE_CASE)

    private val numberedWithColonRegex = Regex("""^(\d+)\.\s+([^:\n]{2,95}):\s*(.*)$""")
    private val numberedPlainRegex = Regex("""^(\d+)\.\s+(.+)$""")
    private val bulletRegex = Regex("""^[•\-*]\s+(.+)$""")
    private val stepRegex = Regex("""^(Step\s+\d+)\s*[:\-→]?\s*(.*)$""", RegexOption.IGNORE_CASE)
    private val calloutRegex = Regex(
        """^(TRAP|KEY RULE|NOTE|TIP|FORMULA|IMPORTANT|WARNING)\s*:\s*(.+)$""",
        RegexOption.IGNORE_CASE
    )

    fun normalizeRawText(rawText: String): List<String> {
        if (rawText.isBlank()) return emptyList()
        val normalized = rawText
            .replace("\r\n", "\n")
            .replace(inlineNumberRegex, "$1\n")
            .replace(inlineBulletRegex, "\n")
            .replace(inlineStepRegex, "\n")

        return normalized
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun parse(rawText: String): List<StudyBlock> {
        val lines = normalizeRawText(rawText)
        if (lines.isEmpty()) return emptyList()

        return lines.map { line -> classifyLine(line) }
    }

    private fun classifyLine(line: String): StudyBlock {
        calloutRegex.matchEntire(line)?.let { m ->
            return StudyBlock.CalloutItem(
                tag = m.groupValues[1].uppercase(),
                body = m.groupValues[2].trim()
            )
        }

        stepRegex.matchEntire(line)?.let { m ->
            val stepLabel = m.groupValues[1].replaceFirstChar { it.uppercase() }
            val rest = m.groupValues[2].trim()
            val (title, body) = splitShortLeadIn(rest, maxLeadLen = 55)
            return StudyBlock.StepItem(
                stepLabel = stepLabel,
                title = title,
                body = body
            )
        }

        numberedWithColonRegex.matchEntire(line)?.let { m ->
            return StudyBlock.NumberedSection(
                number = m.groupValues[1],
                title = m.groupValues[2].trim(),
                body = m.groupValues[3].trim()
            )
        }

        numberedPlainRegex.matchEntire(line)?.let { m ->
            val rest = m.groupValues[2].trim()
            return if (rest.length <= 72 && !rest.endsWith(".")) {
                StudyBlock.NumberedSection(
                    number = m.groupValues[1],
                    title = rest,
                    body = ""
                )
            } else {
                val (lead, body) = splitShortLeadIn(rest, maxLeadLen = 70)
                if (lead != null) {
                    StudyBlock.NumberedSection(
                        number = m.groupValues[1],
                        title = lead,
                        body = body
                    )
                } else {
                    StudyBlock.NumberedSection(
                        number = m.groupValues[1],
                        title = "Key Point ${m.groupValues[1]}",
                        body = rest
                    )
                }
            }
        }

        bulletRegex.matchEntire(line)?.let { m ->
            val content = m.groupValues[1].trim()
            val (leadIn, body) = splitShortLeadIn(content, maxLeadLen = 80)
            return StudyBlock.BulletItem(
                leadIn = leadIn,
                body = body
            )
        }

        return StudyBlock.Paragraph(body = line)
    }

    private fun splitShortLeadIn(text: String, maxLeadLen: Int): Pair<String?, String> {
        val colonIdx = text.indexOf(':')
        if (colonIdx in 2..maxLeadLen) {
            val prefix = text.substring(0, colonIdx).trim()
            val lower = prefix.lowercase()
            if (!lower.endsWith("http") && !lower.endsWith("https")) {
                val remainder = text.substring(colonIdx + 1).trim()
                if (remainder.isNotEmpty()) {
                    return prefix to remainder
                }
            }
        }
        return null to text
    }
}
