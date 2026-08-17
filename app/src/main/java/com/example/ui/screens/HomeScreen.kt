package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AllahName
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.NoorViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: NoorViewModel,
    onNavigateToNames: () -> Unit,
    onNavigateToDuas: () -> Unit,
    onNavigateToTasbih: () -> Unit,
    onNavigateToPrayer: () -> Unit,
    onNavigateToJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentName by viewModel.currentName.collectAsStateWithLifecycle()
    val currentNameIndex by viewModel.currentNameIndex.collectAsStateWithLifecycle()
    val prayerTimings by viewModel.prayerTimings.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val isPlaying by viewModel.audioHelper.isPlaying.collectAsStateWithLifecycle()
    val playingId by viewModel.audioHelper.currentlyPlayingId.collectAsStateWithLifecycle()
    val arabicFontSizeSp by viewModel.arabicFontSizeSp.collectAsStateWithLifecycle()

    val isFavoriteFlow = remember(currentName.id) {
        viewModel.isItemFavorite("name", currentName.id.toString())
    }
    val isFavorite by isFavoriteFlow.collectAsStateWithLifecycle(initialValue = false)

    var showJournalPromptDialog by remember { mutableStateOf(false) }

    val todayDateFormatted = remember {
        val sdf = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        sdf.format(Date())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicPatternBackground(alpha = 0.04f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 16.dp, bottom = 96.dp)
        ) {
            // Header: Serene Islamic Greeting & Date
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "السَّلَامُ عَلَيْكُمْ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NoorGoldRadiant
                    )
                    Text(
                        text = todayDateFormatted,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Quick jump to today's assigned Name of the Day
                Surface(
                    onClick = { viewModel.jumpToTodayName() },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.testTag("today_name_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WbSunny,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Daily Name",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Prayer countdown ticker chip - Elevated & Ultra-Clear
            Surface(
                onClick = onNavigateToPrayer,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_banner_chip")
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Next: ${prayerTimings.nextPrayerName} (${prayerTimings.nextPrayerTimeFormatted})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "in ${com.example.util.PrayerTimeCalculator.formatDurationRemaining(prayerTimings.timeRemainingMillis)} • ${selectedCity.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NoorTealAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View prayer times",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Central Main Card: Animated Name of Allah Card with Swipe Detection
            AnimatedContent(
                targetState = currentName,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(250)) + slideInHorizontally(animationSpec = tween(250)))
                        .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally(animationSpec = tween(200)))
                },
                label = "name_transition"
            ) { targetName ->
                NameOfDayCard(
                    name = targetName,
                    currentIndex = currentNameIndex,
                    totalCount = 99,
                    isPlayingAudio = isPlaying && playingId == "name_${targetName.id}",
                    isFavorite = isFavorite,
                    arabicFontSizeSp = arabicFontSizeSp,
                    onPlayAudio = {
                        viewModel.playRecitation(
                            id = "name_${targetName.id}",
                            arabicText = targetName.arabic,
                            fallbackText = "${targetName.transliteration}. ${targetName.englishMeaning}."
                        )
                    },
                    onToggleFavorite = {
                        viewModel.toggleFavoriteName(targetName, isFavorite)
                    },
                    onNext = { viewModel.nextName() },
                    onPrevious = { viewModel.previousName() },
                    onOpenJournalPrompt = { showJournalPromptDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Quick Spiritual Hub Navigation Cards
            Text(
                text = "Spiritual Sanctuary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "99 Names",
                    subtitle = "Complete list & audio",
                    icon = Icons.Filled.MenuBook,
                    onClick = onNavigateToNames,
                    modifier = Modifier.weight(1f),
                    tag = "quick_action_names"
                )

                QuickActionCard(
                    title = "Dua Library",
                    subtitle = "Moods & supplications",
                    icon = Icons.Filled.Spa,
                    onClick = onNavigateToDuas,
                    modifier = Modifier.weight(1f),
                    tag = "quick_action_duas"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "Tasbih",
                    subtitle = "Gentle haptic counter",
                    icon = Icons.Filled.Fingerprint,
                    onClick = onNavigateToTasbih,
                    modifier = Modifier.weight(1f),
                    tag = "quick_action_tasbih"
                )

                QuickActionCard(
                    title = "Journal",
                    subtitle = "Daily reflections",
                    icon = Icons.Filled.EditNote,
                    onClick = onNavigateToJournal,
                    modifier = Modifier.weight(1f),
                    tag = "quick_action_journal"
                )
            }
        }
    }

    if (showJournalPromptDialog) {
        QuickJournalDialog(
            name = currentName,
            onDismiss = { showJournalPromptDialog = false },
            onSave = { reflectionText, mood ->
                viewModel.addJournalEntry(
                    title = "Reflection on ${currentName.transliteration}",
                    content = reflectionText,
                    prompt = currentName.dailyJournalPrompt,
                    allahNameId = currentName.id,
                    allahName = "${currentName.transliteration} (${currentName.arabic})",
                    mood = mood
                )
                showJournalPromptDialog = false
            }
        )
    }
}

@Composable
fun NameOfDayCard(
    name: AllahName,
    currentIndex: Int,
    totalCount: Int,
    isPlayingAudio: Boolean,
    isFavorite: Boolean,
    arabicFontSizeSp: Int,
    onPlayAudio: () -> Unit,
    onToggleFavorite: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenJournalPrompt: () -> Unit
) {
    var dragAmount by remember { mutableFloatStateOf(0f) }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("name_of_day_card")
            .pointerInput(name.id) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, drag ->
                        dragAmount += drag
                    },
                    onDragEnd = {
                        if (dragAmount < -50) {
                            onNext()
                        } else if (dragAmount > 50) {
                            onPrevious()
                        }
                        dragAmount = 0f
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Card Top Row: Index Badge, Audio Reciter, Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "#${name.id} of $totalCount • ${name.category.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AudioRecitationButton(
                        isPlaying = isPlayingAudio,
                        onClick = onPlayAudio
                    )
                    FavoriteIconButton(
                        isFavorite = isFavorite,
                        onToggle = onToggleFavorite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Decorative Arched Mihrab Frame for Arabic Calligraphy
            IslamicArchFrame {
                Text(
                    text = name.arabic,
                    fontSize = (arabicFontSizeSp + 16).sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = NoorGoldRadiant,
                    textAlign = TextAlign.Center,
                    lineHeight = (arabicFontSizeSp + 26).sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Transliteration & English Meaning
                Text(
                    text = name.transliteration,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = name.englishMeaning,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            IslamicGeometricDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // 2-3 Line Mindful Spiritual Reflection
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.FormatQuote,
                    contentDescription = null,
                    tint = NoorGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = name.reflection,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quranic Reference
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = name.quranicReference,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\"${name.verseText}\"",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Reflection Prompt Button
            FilledTonalButton(
                onClick = onOpenJournalPrompt,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_journal_prompt_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.EditNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reflect: \"${name.dailyJournalPrompt.take(34)}...\"",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Navigation Arrows & Dots for swipe indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("prev_name_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous Name",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Swipe or tap to explore",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("next_name_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next Name",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .height(96.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun QuickJournalDialog(
    name: AllahName,
    onDismiss: () -> Unit,
    onSave: (text: String, mood: String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var reflectionText by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("Peaceful") }
    val moods = listOf("Peaceful", "Grateful", "Anxious", "Contemplative", "Seeking Hope", "Forgiving")

    AlertDialog(
        onDismissRequest = {
            focusManager.clearFocus()
            onDismiss()
        },
        title = {
            Column {
                Text(
                    text = "Reflect with ${name.transliteration}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = name.dailyJournalPrompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Current State of Heart:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    moods.take(3).forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    moods.drop(3).forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = reflectionText,
                    onValueChange = { reflectionText = it },
                    placeholder = { Text("Write your honest reflection...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .testTag("quick_journal_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onSave(reflectionText, selectedMood)
                },
                enabled = reflectionText.isNotBlank(),
                modifier = Modifier.testTag("save_quick_reflection_button")
            ) {
                Text("Save to Journal")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                focusManager.clearFocus()
                onDismiss()
            }) {
                Text("Cancel")
            }
        }
    )
}
