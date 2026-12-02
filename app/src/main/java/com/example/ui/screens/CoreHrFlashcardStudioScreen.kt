package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CoreHrFlashcardItem
import com.example.data.GamificationEngine
import com.example.data.StreakAndFlashcardEngine
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium

enum class FlashcardDeckMode {
    CORE_HR,
    DIFFICULT_REVIEW
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoreHrFlashcardStudioScreen(
    allCoreHrCards: List<CoreHrFlashcardItem>,
    difficultCards: List<CoreHrFlashcardItem>,
    initialMode: FlashcardDeckMode = FlashcardDeckMode.CORE_HR,
    onBack: () -> Unit,
    onToggleDifficult: (CoreHrFlashcardItem) -> Unit,
    onMasterCard: (CoreHrFlashcardItem, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    val adaptive = LocalAdaptiveSpacing.current
    val density = LocalDensity.current.density

    var deckMode by remember(initialMode) { mutableStateOf(initialMode) }
    var selectedDomain by remember { mutableStateOf("ALL") }
    var shuffled by remember { mutableStateOf(false) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    val sessionMasteredIds = remember { mutableStateListOf<String>() }

    val difficultIdSet = remember(difficultCards) {
        difficultCards.map { it.cardId }.toSet()
    }

    val activeDeck = remember(allCoreHrCards, difficultCards, deckMode, selectedDomain, shuffled, shuffleSeed) {
        val base = when (deckMode) {
            FlashcardDeckMode.CORE_HR -> allCoreHrCards
            FlashcardDeckMode.DIFFICULT_REVIEW -> difficultCards
        }
        val filtered = if (selectedDomain == "ALL") {
            base
        } else {
            base.filter { it.domain == selectedDomain }
        }
        if (shuffled && filtered.size > 1) {
            filtered.shuffled(kotlin.random.Random(shuffleSeed))
        } else {
            filtered
        }
    }

    // Reset flip & clamp index cleanly whenever deck mode/filter/size changes
    LaunchedEffect(deckMode, selectedDomain, shuffled, shuffleSeed) {
        currentIndex = 0
        isFlipped = false
    }

    val safeIndex = if (activeDeck.isEmpty()) 0 else currentIndex.coerceIn(0, activeDeck.lastIndex)
    val activeCard = activeDeck.getOrNull(safeIndex)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "Core HR Flashcards",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (deckMode == FlashcardDeckMode.CORE_HR) {
                                "5 Core HR Domains • Flip for definitions"
                            } else {
                                "Personalized Difficult Review Deck"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("flashcard_studio_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Learn tab"
                        )
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "Saved difficult cards count",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${difficultCards.size}",
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = adaptive.screenPaddingH, vertical = adaptive.screenPaddingV),
            verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
        ) {
            // 1. Mode Switcher (Core HR Topics vs. Difficult Review Deck)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = deckMode == FlashcardDeckMode.CORE_HR,
                    onClick = { deckMode = FlashcardDeckMode.CORE_HR },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Core HR (${allCoreHrCards.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_mode_core_hr")
                )
                FilterChip(
                    selected = deckMode == FlashcardDeckMode.DIFFICULT_REVIEW,
                    onClick = { deckMode = FlashcardDeckMode.DIFFICULT_REVIEW },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Difficult (${difficultCards.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.tertiary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flashcard_mode_difficult")
                )
            }

            // 2. Domain Filter + Shuffle Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = shuffled,
                    onClick = {
                        if (!shuffled) {
                            shuffleSeed += 1
                            shuffled = true
                        } else {
                            shuffled = false
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = "Shuffle deck",
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = { Text(if (shuffled) "Shuffled" else "Shuffle") },
                    modifier = Modifier.testTag("flashcard_shuffle_chip")
                )
                FilterChip(
                    selected = selectedDomain == "ALL",
                    onClick = { selectedDomain = "ALL" },
                    label = { Text("All Core HR") },
                    modifier = Modifier.testTag("flashcard_domain_all")
                )
                StreakAndFlashcardEngine.coreHrDomains.forEach { domain ->
                    FilterChip(
                        selected = selectedDomain == domain,
                        onClick = { selectedDomain = domain },
                        label = { Text(StreakAndFlashcardEngine.shortDomainLabel(domain)) },
                        modifier = Modifier.testTag("flashcard_domain_${StreakAndFlashcardEngine.shortDomainLabel(domain).lowercase().replace(" ", "_")}")
                    )
                }
            }

            if (activeCard == null) {
                // Celebratory Empty State
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.14f),
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Deck cleared",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Text(
                            text = if (deckMode == FlashcardDeckMode.DIFFICULT_REVIEW) {
                                if (selectedDomain == "ALL") {
                                    "Your Difficult Review Deck Is Clear!"
                                } else {
                                    "No Difficult Cards in ${StreakAndFlashcardEngine.shortDomainLabel(selectedDomain)}"
                                }
                            } else {
                                "No Core HR Flashcards in This Filter"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (deckMode == FlashcardDeckMode.DIFFICULT_REVIEW) {
                                "While studying Core HR cards or chapters, tap 'Save Difficult' on any tricky statutory limit or concept to build your focused review queue."
                            } else {
                                "Switch back to All Core HR to browse all Labour Codes, Industrial Relations, HRM, OB, and HRD flashcards."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                selectedDomain = "ALL"
                                deckMode = FlashcardDeckMode.CORE_HR
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_empty_switch_core_btn")
                        ) {
                            Icon(Icons.Filled.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Study Core HR Topics")
                        }
                    }
                }
            } else {
                val isSavedDifficult = activeCard.cardId in difficultIdSet
                val alreadyMasteredInSession = activeCard.cardId in sessionMasteredIds

                // 3. Progress Header
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Card ${safeIndex + 1} of ${activeDeck.size}",
                            style = MonoMetricMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${sessionMasteredIds.size} mastered this session",
                            style = MonoLabelSmall,
                            color = EmeraldSuccess
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (safeIndex + 1).toFloat() / activeDeck.size.coerceAtLeast(1).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (deckMode == FlashcardDeckMode.DIFFICULT_REVIEW) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                // 4. Interactive 3D Y-Axis Flip Flashcard
                val rotation by animateFloatAsState(
                    targetValue = if (isFlipped) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "core_hr_flashcard_flip"
                )
                val showingBack = rotation > 90f

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!showingBack) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            EmeraldSuccess.copy(alpha = 0.12f)
                        }
                    ),
                    border = BorderStroke(
                        width = 1.75.dp,
                        color = when {
                            showingBack -> EmeraldSuccess.copy(alpha = 0.7f)
                            isSavedDifficult -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f)
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 270.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clickable(
                            role = Role.Button,
                            onClickLabel = if (isFlipped) "Flip to concept prompt" else "Flip to reveal definition",
                            onClick = { isFlipped = !isFlipped }
                        )
                        .testTag("studio_flashcard_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 270.dp)
                            .graphicsLayer {
                                // Counter-rotate text on back face so it reads left-to-right cleanly
                                if (showingBack) rotationY = 180f
                            }
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top metadata pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (!showingBack) MaterialTheme.colorScheme.primary else EmeraldSuccess,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (!showingBack) "CONCEPT • ${activeCard.tag}" else "DEFINITION • ${activeCard.tag}",
                                    style = MonoLabelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (isSavedDifficult) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "DIFFICULT",
                                        style = MonoLabelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Card Content Body
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (!showingBack) activeCard.front else activeCard.back,
                                style = if (!showingBack) {
                                    MaterialTheme.typography.headlineSmall
                                } else {
                                    MaterialTheme.typography.bodyLarge
                                },
                                fontWeight = if (!showingBack) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Footer: Chapter provenance + Flip prompt
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${StreakAndFlashcardEngine.shortDomainLabel(activeCard.domain)} • ${activeCard.topicTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Flip,
                                    contentDescription = null,
                                    tint = if (!showingBack) MaterialTheme.colorScheme.primary else EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (!showingBack) "Tap card to flip for definition" else "Tap card to return to prompt",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (!showingBack) MaterialTheme.colorScheme.primary else EmeraldSuccess
                                )
                            }
                        }
                    }
                }

                // 5. Primary Study Actions: Save Difficult + Mastered (+15 XP)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onToggleDifficult(activeCard) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isSavedDifficult) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (isSavedDifficult) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("studio_toggle_difficult_btn")
                    ) {
                        Icon(
                            imageVector = if (isSavedDifficult) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSavedDifficult) "Remove from Difficult Review Deck" else "Save to Difficult Review Deck",
                            tint = if (isSavedDifficult) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSavedDifficult) "Saved Difficult" else "Save Difficult",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            val awardXp = !alreadyMasteredInSession
                            if (awardXp) {
                                sessionMasteredIds.add(activeCard.cardId)
                            }
                            onMasterCard(activeCard, awardXp)
                            // Smoothly advance to the next card
                            isFlipped = false
                            if (deckMode == FlashcardDeckMode.DIFFICULT_REVIEW) {
                                // Current card will be removed from Difficult Review Deck; keep index clamped
                                val remainingCount = (activeDeck.size - 1).coerceAtLeast(1)
                                currentIndex = safeIndex.coerceAtMost(remainingCount - 1)
                            } else if (activeDeck.size > 1) {
                                currentIndex = (safeIndex + 1) % activeDeck.size
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("studio_mastered_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Mark mastered",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                deckMode == FlashcardDeckMode.DIFFICULT_REVIEW ->
                                    if (alreadyMasteredInSession) "Mastered ✓" else "Mastered +${GamificationEngine.XP_FLASHCARD_MASTERED}"
                                alreadyMasteredInSession -> "Mastered ✓"
                                else -> "Mastered +${GamificationEngine.XP_FLASHCARD_MASTERED} XP"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 6. Prev / Flip / Next Navigation Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            currentIndex = if (safeIndex == 0) activeDeck.lastIndex else safeIndex - 1
                            isFlipped = false
                        },
                        enabled = activeDeck.size > 1,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("studio_prev_card_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous card",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Prev")
                    }

                    FilledTonalButton(
                        onClick = { isFlipped = !isFlipped },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("studio_flip_card_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flip,
                            contentDescription = "Flip flashcard",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isFlipped) "Prompt" else "Flip")
                    }

                    OutlinedButton(
                        onClick = {
                            currentIndex = (safeIndex + 1) % activeDeck.size
                            isFlipped = false
                        },
                        enabled = activeDeck.size > 1,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("studio_next_card_btn")
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next card",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
