package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.PrayerLogEntity
import com.example.ui.components.IslamicPatternBackground
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.NoorGold
import com.example.ui.viewmodel.NoorViewModel
import com.example.util.CityLocation
import com.example.util.PrayerTimeCalculator
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrayerScreen(
    viewModel: NoorViewModel,
    modifier: Modifier = Modifier
) {
    val prayerTimings by viewModel.prayerTimings.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val todayLog by viewModel.todayPrayerLog.collectAsStateWithLifecycle()

    var showCityDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicPatternBackground(alpha = 0.03f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            NoorTopBar(
                title = "Prayer & Qibla",
                subtitle = "Timings & Spiritual Accountability",
                actions = {
                    FilledTonalButton(
                        onClick = { showCityDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("change_city_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedCity.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                // Next Prayer Live Countdown Hero Card
                NextPrayerHeroCard(
                    prayerTimings = prayerTimings,
                    cityName = selectedCity.name
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Daily 5 Prayers Checklist
                Text(
                    text = "Daily Prayer Checklist",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))

                val prayersList = listOf(
                    Triple("Fajr", prayerTimings.fajr, todayLog?.fajr ?: false),
                    Triple("Sunrise", prayerTimings.sunrise, null),
                    Triple("Dhuhr", prayerTimings.dhuhr, todayLog?.dhuhr ?: false),
                    Triple("Asr", prayerTimings.asr, todayLog?.asr ?: false),
                    Triple("Maghrib", prayerTimings.maghrib, todayLog?.maghrib ?: false),
                    Triple("Isha", prayerTimings.isha, todayLog?.isha ?: false)
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        prayersList.forEachIndexed { index, (name, time, isDone) ->
                            PrayerTimingRow(
                                prayerName = name,
                                time = time,
                                isCompleted = isDone,
                                isCurrent = prayerTimings.currentPrayerName.equals(name, ignoreCase = true),
                                onToggle = {
                                    if (isDone != null) {
                                        viewModel.togglePrayerCompleted(name)
                                    }
                                }
                            )
                            if (index < prayersList.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Qibla Direction Compass Dial
                Text(
                    text = "Qibla Direction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))

                QiblaCompassCard(
                    qiblaDeg = prayerTimings.qiblaDirectionDeg,
                    cityName = selectedCity.name
                )
            }
        }
    }

    if (showCityDialog) {
        CitySelectionDialog(
            selectedCity = selectedCity,
            onSelect = { city ->
                viewModel.selectCity(city)
                showCityDialog = false
            },
            onDismiss = { showCityDialog = false }
        )
    }
}

@Composable
fun NextPrayerHeroCard(
    prayerTimings: com.example.util.PrayerTimings,
    cityName: String
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_prayer_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Next Obligation",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = cityName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = prayerTimings.nextPrayerName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Begins at ${prayerTimings.nextPrayerTimeFormatted}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = com.example.util.PrayerTimeCalculator.formatDurationRemaining(prayerTimings.timeRemainingMillis),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NoorGold
                    )
                    Text(
                        text = "remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Linear Progress Bar
            LinearProgressIndicator(
                progress = { prayerTimings.progressToNextPrayer },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = NoorGold,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            )
        }
    }
}

@Composable
fun PrayerTimingRow(
    prayerName: String,
    time: String,
    isCompleted: Boolean?,
    isCurrent: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else Color.Transparent
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrent) NoorGold
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = prayerName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = time,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (isCompleted != null) {
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("prayer_check_$prayerName")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = "Mark $prayerName as done",
                        tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QiblaCompassCard(
    qiblaDeg: Double,
    cityName: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_compass_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bearing from $cityName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${qiblaDeg.toInt()}° N",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Compass Dial Canvas
            val primaryColor = MaterialTheme.colorScheme.primary
            val outlineColor = MaterialTheme.colorScheme.outline
            val goldColor = NoorGold

            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width / 2f - 8.dp.toPx()

                    // Outer dial circle
                    drawCircle(
                        color = outlineColor.copy(alpha = 0.3f),
                        radius = radius,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Cardinal marks
                    for (deg in 0 until 360 step 30) {
                        val rad = Math.toRadians(deg.toDouble())
                        val isCardinal = deg % 90 == 0
                        val markLength = if (isCardinal) 12.dp.toPx() else 6.dp.toPx()
                        val start = Offset(
                            center.x + (radius - markLength) * sin(rad).toFloat(),
                            center.y - (radius - markLength) * cos(rad).toFloat()
                        )
                        val end = Offset(
                            center.x + radius * sin(rad).toFloat(),
                            center.y - radius * cos(rad).toFloat()
                        )
                        drawLine(
                            color = if (isCardinal) primaryColor else outlineColor.copy(alpha = 0.5f),
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.dp.toPx()
                        )
                    }

                    // Rotating Qibla Needle pointing toward Mecca
                    rotate(degrees = qiblaDeg.toFloat(), pivot = center) {
                        // Kaaba Direction Pointer (Gold Arrow)
                        val needlePath = Path().apply {
                            moveTo(center.x, center.y - radius + 16.dp.toPx())
                            lineTo(center.x - 10.dp.toPx(), center.y)
                            lineTo(center.x + 10.dp.toPx(), center.y)
                            close()
                        }
                        drawPath(needlePath, color = goldColor)

                        // Tail Pointer
                        val tailPath = Path().apply {
                            moveTo(center.x, center.y + radius - 16.dp.toPx())
                            lineTo(center.x - 7.dp.toPx(), center.y)
                            lineTo(center.x + 7.dp.toPx(), center.y)
                            close()
                        }
                        drawPath(tailPath, color = outlineColor.copy(alpha = 0.4f))

                        drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = center)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Point top of phone toward ${qiblaDeg.toInt()}° for Kaaba (Makkah)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CitySelectionDialog(
    selectedCity: CityLocation,
    onSelect: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Select Location",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp)
            ) {
                items(PrayerTimeCalculator.popularCities) { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(city) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (city.name == selectedCity.name) FontWeight.Bold else FontWeight.Normal,
                                color = if (city.name == selectedCity.name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = city.country,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (city.name == selectedCity.name) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
