package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ReadingScale
import com.example.data.StructuredStudyParser
import com.example.data.StudyBlock
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InterFamily
import com.example.ui.theme.MonoLabelSmall

/**
 * Inline A- / A / A+ reading font-size control for long-session mobile study.
 */
@Composable
fun ReadingScaleSelectorBar(
    selected: ReadingScale,
    onSelect: (ReadingScale) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Reading Text Size",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReadingScale.entries.forEach { scale ->
                    val isSelected = scale == selected
                    Surface(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(scale) }
                            .testTag("reading_scale_${scale.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = scale.shortLabel,
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders structured exam notes, walkthroughs, PSU case studies, and AI reports with
 * numbered bold headings, hanging-indent bullets with bold lead-ins, step timelines, and callouts.
 */
@Composable
fun StructuredStudyText(
    rawText: String,
    readingScale: ReadingScale = ReadingScale.STANDARD,
    modifier: Modifier = Modifier
) {
    val blocks = remember(rawText) { StructuredStudyParser.parse(rawText) }
    val bodyStyle = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = readingScale.bodySp.sp,
        lineHeight = readingScale.lineHeightSp.sp,
        color = MaterialTheme.colorScheme.onSurface
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is StudyBlock.NumberedSection -> {
                    NumberedSectionView(block = block, bodyStyle = bodyStyle)
                }
                is StudyBlock.BulletItem -> {
                    BulletItemView(block = block, bodyStyle = bodyStyle)
                }
                is StudyBlock.StepItem -> {
                    StepTimelineCard(block = block, bodyStyle = bodyStyle)
                }
                is StudyBlock.CalloutItem -> {
                    CalloutBlockCard(block = block, bodyStyle = bodyStyle)
                }
                is StudyBlock.Paragraph -> {
                    Text(
                        text = highlightStatutoryTerms(
                            text = block.body,
                            highlightColor = MaterialTheme.colorScheme.primary
                        ),
                        style = bodyStyle
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberedSectionView(
    block: StudyBlock.NumberedSection,
    bodyStyle: TextStyle
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = block.number,
                        style = MonoLabelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            if (block.body.isNotBlank()) {
                Text(
                    text = highlightStatutoryTerms(
                        text = block.body,
                        highlightColor = MaterialTheme.colorScheme.primary
                    ),
                    style = bodyStyle
                )
            }
        }
    }
}

@Composable
private fun BulletItemView(
    block: StudyBlock.BulletItem,
    bodyStyle: TextStyle
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(10.dp))
        val annotated = if (!block.leadIn.isNullOrBlank()) {
            buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    append(block.leadIn)
                    append(": ")
                }
                append(
                    highlightStatutoryTerms(
                        text = block.body,
                        highlightColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        } else {
            highlightStatutoryTerms(
                text = block.body,
                highlightColor = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = annotated,
            style = bodyStyle,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StepTimelineCard(
    block: StudyBlock.StepItem,
    bodyStyle: TextStyle
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NonWrappingPill(
                    text = block.stepLabel.uppercase(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (!block.title.isNullOrBlank()) {
                    Text(
                        text = block.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (block.body.isNotBlank()) {
                Text(
                    text = highlightStatutoryTerms(
                        text = block.body,
                        highlightColor = MaterialTheme.colorScheme.primary
                    ),
                    style = bodyStyle
                )
            }
        }
    }
}

@Composable
private fun CalloutBlockCard(
    block: StudyBlock.CalloutItem,
    bodyStyle: TextStyle
) {
    val isAlert = block.tag == "TRAP" || block.tag == "WARNING"
    val isTip = block.tag == "TIP" || block.tag == "NOTE"
    val accent = when {
        isAlert -> AmberWarning
        isTip -> EmeraldSuccess
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        color = accent.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(28.dp)
                    .padding(top = 10.dp)
                    .background(accent, RoundedCornerShape(2.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NonWrappingPill(
                    text = block.tag,
                    containerColor = accent.copy(alpha = 0.18f),
                    contentColor = accent
                )
                Text(
                    text = highlightStatutoryTerms(
                        text = block.body,
                        highlightColor = accent
                    ),
                    style = bodyStyle
                )
            }
        }
    }
}

private val statutoryHighlightRegex = Regex(
    """(\b\d+(?:\.\d+)?%|\bSec(?:tion)?\.?\s*\d+[A-Za-z0-9()]*|\bArticle\s+\d+[A-Za-z0-9()]*|\b(?:19|20)\d{2}\b)"""
)

private fun highlightStatutoryTerms(text: String, highlightColor: Color): AnnotatedString {
    val matches = statutoryHighlightRegex.findAll(text).toList()
    if (matches.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        var cursor = 0
        for (m in matches) {
            if (m.range.first > cursor) {
                append(text.substring(cursor, m.range.first))
            }
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    color = highlightColor
                )
            ) {
                append(m.value)
            }
            cursor = m.range.last + 1
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
}
