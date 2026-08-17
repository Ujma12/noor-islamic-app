package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AllahName
import com.example.data.model.NameCategory
import com.example.ui.components.AudioRecitationButton
import com.example.ui.components.FavoriteIconButton
import com.example.ui.components.IslamicPatternBackground
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.NoorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NamesListScreen(
    viewModel: NoorViewModel,
    onSelectNameAndGoHome: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredNames by viewModel.filteredNames.collectAsStateWithLifecycle()
    val searchQuery by viewModel.nameSearchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedNameCategory.collectAsStateWithLifecycle()
    val isPlaying by viewModel.audioHelper.isPlaying.collectAsStateWithLifecycle()
    val playingId by viewModel.audioHelper.currentlyPlayingId.collectAsStateWithLifecycle()
    val arabicFontSizeSp by viewModel.arabicFontSizeSp.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var selectedNameForDetail by remember { mutableStateOf<AllahName?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicPatternBackground(alpha = 0.03f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
        ) {
            NoorTopBar(
                title = "99 Divine Names",
                subtitle = "Asma'ul Husna • The Most Beautiful Names"
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setNameSearchQuery(it) },
                placeholder = { Text("Search by name, meaning, or reflection...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            viewModel.setNameSearchQuery("")
                            focusManager.clearFocus()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .testTag("names_search_bar")
            )

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.setSelectedNameCategory(null) },
                        label = { Text("All (99)") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("category_chip_all")
                    )
                }
                items(NameCategory.values()) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            viewModel.setSelectedNameCategory(
                                if (selectedCategory == category) null else category
                            )
                        },
                        label = { Text(category.displayName) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("category_chip_${category.name}")
                    )
                }
            }

            // Names List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredNames, key = { it.id }) { name ->
                    val isFavFlow = remember(name.id) {
                        viewModel.isItemFavorite("name", name.id.toString())
                    }
                    val isFav by isFavFlow.collectAsStateWithLifecycle(initialValue = false)

                    NameListItemCard(
                        name = name,
                        isPlaying = isPlaying && playingId == "name_${name.id}",
                        isFavorite = isFav,
                        arabicFontSizeSp = arabicFontSizeSp,
                        onPlayAudio = {
                            viewModel.playRecitation(
                                id = "name_${name.id}",
                                arabicText = name.arabic,
                                fallbackText = "${name.transliteration}. ${name.englishMeaning}."
                            )
                        },
                        onToggleFavorite = {
                            viewModel.toggleFavoriteName(name, isFav)
                        },
                        onClick = { selectedNameForDetail = name }
                    )
                }

                if (filteredNames.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.SearchOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No Divine Names match \"$searchQuery\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedNameForDetail?.let { name ->
        NameDetailModalBottomSheet(
            name = name,
            isPlayingAudio = isPlaying && playingId == "name_${name.id}",
            arabicFontSizeSp = arabicFontSizeSp,
            onDismiss = { selectedNameForDetail = null },
            onPlayAudio = {
                viewModel.playRecitation(
                    id = "name_${name.id}",
                    arabicText = name.arabic,
                    fallbackText = "${name.transliteration}. ${name.englishMeaning}."
                )
            },
            onMakeNameOfDay = {
                onSelectNameAndGoHome(name.id)
                selectedNameForDetail = null
            }
        )
    }
}

@Composable
fun NameListItemCard(
    name: AllahName,
    isPlaying: Boolean,
    isFavorite: Boolean,
    arabicFontSizeSp: Int,
    onPlayAudio: () -> Unit,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("name_list_item_${name.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Number badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${name.id}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = name.transliteration,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = name.englishMeaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Arabic Script
                Text(
                    text = name.arabic,
                    fontSize = (arabicFontSizeSp + 4).sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = NoorGoldRadiant,
                    modifier = Modifier.padding(end = 4.dp)
                )

                AudioRecitationButton(
                    isPlaying = isPlaying,
                    onClick = onPlayAudio
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameDetailModalBottomSheet(
    name: AllahName,
    isPlayingAudio: Boolean,
    arabicFontSizeSp: Int,
    onDismiss: () -> Unit,
    onPlayAudio: () -> Unit,
    onMakeNameOfDay: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Arabic Display with Arch Frame
            com.example.ui.components.IslamicArchFrame {
                Text(
                    text = name.arabic,
                    fontSize = (arabicFontSizeSp + 16).sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = NoorGoldRadiant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = name.transliteration,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = name.englishMeaning,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = name.category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Reflection
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Spiritual Contemplation",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = name.reflection,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${name.quranicReference}: \"${name.verseText}\"",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPlayAudio,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPlayingAudio) "Stop Audio" else "Recite")
                }

                Button(
                    onClick = onMakeNameOfDay,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Focus on Home")
                }
            }
        }
    }
}
