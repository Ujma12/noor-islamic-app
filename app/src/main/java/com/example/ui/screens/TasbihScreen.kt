package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.IslamicArchFrame
import com.example.ui.components.IslamicPatternBackground
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.NoorViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TasbihScreen(
    viewModel: NoorViewModel,
    modifier: Modifier = Modifier
) {
    val selectedDhikr by viewModel.selectedDhikr.collectAsStateWithLifecycle()
    val tasbihCount by viewModel.tasbihCount.collectAsStateWithLifecycle()
    val tasbihTarget by viewModel.tasbihTarget.collectAsStateWithLifecycle()
    val totalDhikr by viewModel.totalDhikrCount.collectAsStateWithLifecycle()
    val arabicFontSizeSp by viewModel.arabicFontSizeSp.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    var isPressedAnimation by remember { mutableStateOf(false) }

    val scaleSpring by animateFloatAsState(
        targetValue = if (isPressedAnimation) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tasbih_bounce"
    )

    val progress = remember(tasbihCount, tasbihTarget) {
        if (tasbihTarget > 0) (tasbihCount.toFloat() / tasbihTarget.toFloat()).coerceIn(0f, 1f)
        else 0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "tasbih_progress"
    )

    val isMilestone = tasbihCount > 0 && tasbihCount % tasbihTarget == 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicPatternBackground(alpha = 0.04f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NoorTopBar(
                title = "Digital Tasbih",
                subtitle = "Mindful Remembrance of Allah (Dhikr)",
                actions = {
                    IconButton(
                        onClick = { viewModel.resetTasbih() },
                        modifier = Modifier.testTag("reset_tasbih_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = "Reset count",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            // Dhikr Presets Carousel with Elevated Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.dhikrPresets) { preset ->
                    val isSelected = selectedDhikr == preset
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectDhikrPreset(preset) },
                        label = {
                            Text(
                                text = preset.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("dhikr_preset_${preset.title}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Dhikr Target Selector
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Goal:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(33, 99, 100, 500).forEach { target ->
                    val isTargetSelected = tasbihTarget == target
                    FilterChip(
                        selected = isTargetSelected,
                        onClick = { viewModel.setTasbihTarget(target) },
                        label = { Text("$target") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NoorGoldContainer,
                            selectedLabelColor = NoorGoldRadiant
                        )
                    )
                }
            }

            // Milestone Banner animation
            AnimatedVisibility(
                visible = isMilestone,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NoorGoldRadiant,
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = NoorDarkBackground,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Masha'Allah! Completed $tasbihTarget repetitions",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = NoorDarkBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Central Interactive Tasbih Bead Tap Area with Spring Physics
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

                // Circular Progress Arc
                Canvas(modifier = Modifier.size(280.dp)) {
                    val strokeWidth = 14.dp.toPx()
                    // Track
                    drawCircle(
                        color = surfaceVariant.copy(alpha = 0.5f),
                        style = Stroke(width = strokeWidth)
                    )
                    // Progress Arc with Gold Glow
                    drawArc(
                        color = NoorGoldRadiant,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Inner Interactive Tap Sphere
                Surface(
                    onClick = {
                        coroutineScope.launch {
                            isPressedAnimation = true
                            delay(90)
                            isPressedAnimation = false
                        }
                        viewModel.incrementTasbih()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 10.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        2.dp,
                        Brush.verticalGradient(
                            listOf(NoorGoldRadiant.copy(alpha = 0.7f), MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        )
                    ),
                    modifier = Modifier
                        .size(240.dp)
                        .scale(scaleSpring)
                        .testTag("tasbih_tap_area")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = selectedDhikr.arabic,
                            fontSize = (arabicFontSizeSp + 4).sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = NoorGoldRadiant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = selectedDhikr.transliteration,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Big Counter Number
                        AnimatedContent(
                            targetState = tasbihCount,
                            transitionSpec = {
                                (slideInVertically { height -> height } + fadeIn())
                                    .togetherWith(slideOutVertically { height -> -height } + fadeOut())
                            },
                            label = "count_transition"
                        ) { count ->
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "target: $tasbihTarget",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Bottom Dhikr Meaning & Lifetime Counter Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "\"${selectedDhikr.translation}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Spa,
                            contentDescription = null,
                            tint = NoorGoldRadiant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Total Recorded Dhikr: ${totalDhikr ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
