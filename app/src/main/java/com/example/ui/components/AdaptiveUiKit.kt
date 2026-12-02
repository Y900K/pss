package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall

enum class AdaptiveWindowTier(val label: String) {
    COMPACT_PHONE("Compact Phone"),
    STANDARD_PHONE("Standard Phone"),
    MEDIUM_FOLDABLE("Medium / Foldable"),
    EXPANDED_TABLET("Expanded / Tablet")
}

data class AdaptiveSpacing(
    val tier: AdaptiveWindowTier,
    val screenPaddingH: Dp,
    val screenPaddingV: Dp,
    val sectionGap: Dp,
    val cardPadding: Dp,
    val chipSpacing: Dp,
    val chartHeight: Dp,
    val maxContentWidth: Dp,
    val heroAspectRatio: Float,
    val isCompactPhone: Boolean
)

fun adaptiveSpacingForWidth(availableWidth: Dp): AdaptiveSpacing {
    return when {
        availableWidth < 380.dp -> AdaptiveSpacing(
            tier = AdaptiveWindowTier.COMPACT_PHONE,
            screenPaddingH = 12.dp,
            screenPaddingV = 10.dp,
            sectionGap = 12.dp,
            cardPadding = 12.dp,
            chipSpacing = 6.dp,
            chartHeight = 152.dp,
            maxContentWidth = 600.dp,
            heroAspectRatio = 16f / 9.5f,
            isCompactPhone = true
        )
        availableWidth < 600.dp -> AdaptiveSpacing(
            tier = AdaptiveWindowTier.STANDARD_PHONE,
            screenPaddingH = 16.dp,
            screenPaddingV = 12.dp,
            sectionGap = 16.dp,
            cardPadding = 16.dp,
            chipSpacing = 8.dp,
            chartHeight = 176.dp,
            maxContentWidth = 720.dp,
            heroAspectRatio = 16f / 9f,
            isCompactPhone = false
        )
        availableWidth < 840.dp -> AdaptiveSpacing(
            tier = AdaptiveWindowTier.MEDIUM_FOLDABLE,
            screenPaddingH = 22.dp,
            screenPaddingV = 16.dp,
            sectionGap = 18.dp,
            cardPadding = 18.dp,
            chipSpacing = 10.dp,
            chartHeight = 200.dp,
            maxContentWidth = 820.dp,
            heroAspectRatio = 16f / 8.5f,
            isCompactPhone = false
        )
        else -> AdaptiveSpacing(
            tier = AdaptiveWindowTier.EXPANDED_TABLET,
            screenPaddingH = 28.dp,
            screenPaddingV = 20.dp,
            sectionGap = 20.dp,
            cardPadding = 20.dp,
            chipSpacing = 10.dp,
            chartHeight = 220.dp,
            maxContentWidth = 920.dp,
            heroAspectRatio = 16f / 8f,
            isCompactPhone = false
        )
    }
}

val LocalAdaptiveSpacing = compositionLocalOf { adaptiveSpacingForWidth(412.dp) }

/**
 * Sanitizes raw network, AI provider, JSON, or database exception messages into
 * calm, concise, plain-English recovery guidance without exposing stack traces.
 */
object UiErrorSanitizer {
    fun toFriendlyMessage(raw: String?): String {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) {
            return "Something went wrong temporarily. Tap Retry or Auto-Heal to continue."
        }
        val lower = text.lowercase()
        return when {
            lower.contains("unknownhost") ||
                lower.contains("unable to resolve") ||
                lower.contains("no address associated") ||
                lower.contains("network is unreachable") ||
                lower.contains("failed to connect") ||
                lower.contains("econnrefused") ||
                lower.contains("offline") ->
                "You appear to be offline. Preloaded study materials remain available — tap Retry once reconnected."

            lower.contains("timeout") ||
                lower.contains("timed out") ||
                lower.contains("deadline exceeded") ||
                lower.contains("504") ->
                "The live service took too long to respond. Tap Retry or run Auto-Heal to continue smoothly."

            lower.contains("401") ||
                lower.contains("403") ||
                lower.contains("429") ||
                lower.contains("quota") ||
                lower.contains("rate limit") ||
                lower.contains("unauthorized") ||
                lower.contains("app check") ||
                lower.contains("api key") ->
                "Live AI access or quota is momentarily unavailable. Retry shortly or continue with offline study tools."

            lower.contains("410") ||
                lower.contains("end of life") ||
                lower.contains("502") ||
                lower.contains("503") ||
                lower.contains("500") ||
                lower.contains("model") && lower.contains("not found") ->
                "The live AI service is temporarily unavailable. Tap Retry to re-route or use Auto-Heal."

            lower.contains("json") ||
                lower.contains("serialization") ||
                lower.contains("malformed") ||
                lower.contains("unexpected token") ||
                lower.contains("eofexception") ->
                "Received an incomplete response from the AI service. Tap Retry for a fresh attempt."

            lower.contains("sqlite") ||
                lower.contains("database") ||
                lower.contains("cursor") ||
                lower.contains("room") && lower.contains("error") ->
                "Your local study vault hit a brief hiccup. Tap Auto-Heal to verify and repair your records safely."

            else -> {
                val cleaned = text
                    .replace(Regex("""[a-zA-Z0-9_.]*(Exception|Error|Throwable)\s*:\s*"""), "")
                    .replace(Regex("""\s+"""), " ")
                    .trim()
                if (cleaned.isBlank()) {
                    "Something went wrong temporarily. Tap Retry or Auto-Heal to continue."
                } else if (cleaned.length > 160) {
                    cleaned.take(157).trimEnd() + "…"
                } else {
                    cleaned
                }
            }
        }
    }
}

enum class BannerSeverity {
    ERROR,
    OFFLINE_FALLBACK,
    AUTO_HEALED
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubtleRecoveryBanner(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier,
    severity: BannerSeverity = BannerSeverity.ERROR,
    title: String? = null,
    retryLabel: String = "Retry",
    onRetry: (() -> Unit)? = null,
    onAutoHeal: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    testTagPrefix: String = "recovery_banner"
) {
    val adaptive = LocalAdaptiveSpacing.current
    val friendlyMessage = UiErrorSanitizer.toFriendlyMessage(message)

    val accentColor = when (severity) {
        BannerSeverity.ERROR -> MaterialTheme.colorScheme.error
        BannerSeverity.OFFLINE_FALLBACK -> MaterialTheme.colorScheme.tertiary
        BannerSeverity.AUTO_HEALED -> EmeraldSuccess
    }
    val containerColor = when (severity) {
        BannerSeverity.ERROR -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
        BannerSeverity.OFFLINE_FALLBACK -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
        BannerSeverity.AUTO_HEALED -> EmeraldSuccess.copy(alpha = 0.12f)
    }
    val resolvedIcon = when (severity) {
        BannerSeverity.ERROR -> Icons.Filled.WarningAmber
        BannerSeverity.OFFLINE_FALLBACK -> Icons.Filled.CloudOff
        BannerSeverity.AUTO_HEALED -> Icons.Filled.CheckCircle
    }
    val resolvedTitle = title ?: when (severity) {
        BannerSeverity.ERROR -> "Quick Recovery"
        BannerSeverity.OFFLINE_FALLBACK -> "Offline Fallback Active"
        BannerSeverity.AUTO_HEALED -> "Auto-Heal Ready"
    }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.32f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTagPrefix)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = adaptive.cardPadding,
                    vertical = (adaptive.cardPadding - 4.dp).coerceAtLeast(10.dp)
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = resolvedIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = resolvedTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = friendlyMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (onDismiss != null) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("${testTagPrefix}_dismiss_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss recovery notice",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (onRetry != null || onAutoHeal != null) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (onRetry != null) {
                            FilledTonalButton(
                                onClick = onRetry,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("${testTagPrefix}_retry_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = retryLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                        if (onAutoHeal != null) {
                            OutlinedButton(
                                onClick = onAutoHeal,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("${testTagPrefix}_auto_heal_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BuildCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Auto-Heal",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class QuickJumpItem(
    val id: String,
    val label: String,
    val targetIndex: Int
)

@Composable
fun QuickJumpBar(
    items: List<QuickJumpItem>,
    activeId: String,
    onSelect: (QuickJumpItem) -> Unit,
    modifier: Modifier = Modifier,
    focusModeActive: Boolean = false,
    focusActiveLabel: String = "Expand All",
    focusInactiveLabel: String = "Visual Focus",
    onToggleFocusMode: (() -> Unit)? = null,
    testTagPrefix: String = "quick_jump"
) {
    val adaptive = LocalAdaptiveSpacing.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onToggleFocusMode != null) {
                FilterChip(
                    selected = focusModeActive,
                    onClick = onToggleFocusMode,
                    leadingIcon = {
                        Icon(
                            imageVector = if (focusModeActive) Icons.Filled.UnfoldMore else Icons.Filled.UnfoldLess,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (focusModeActive) focusActiveLabel else focusInactiveLabel,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_focus_toggle")
                )
            }

            items.forEach { item ->
                val isSelected = item.id == activeId
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(item) },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("${testTagPrefix}_${item.id}")
                )
            }
        }
    }
}

@Composable
fun NonWrappingPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = text,
                style = MonoLabelSmall,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ExpandableVisualCard(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    badgeColor: Color = MaterialTheme.colorScheme.primary,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    testTag: String = "expandable_card",
    content: @Composable () -> Unit
) {
    val adaptive = LocalAdaptiveSpacing.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "expand_chevron_$testTag"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (expanded) "Collapse $title" else "Expand $title",
                        onClick = onToggle
                    )
                    .testTag(testTag)
                    .padding(horizontal = adaptive.cardPadding, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!badgeText.isNullOrBlank()) {
                        NonWrappingPill(
                            text = badgeText,
                            containerColor = badgeColor.copy(alpha = 0.14f),
                            contentColor = badgeColor,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse section" else "Expand section",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = borderColor.copy(alpha = 0.65f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(adaptive.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}
