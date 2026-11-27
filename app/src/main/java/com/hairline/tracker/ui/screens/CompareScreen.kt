package com.hairline.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.hairline.tracker.data.DateUtils
import com.hairline.tracker.data.PhotoAngle
import com.hairline.tracker.data.PhotoEntry
import com.hairline.tracker.ui.HairlineUiState
import com.hairline.tracker.ui.components.AngleSilhouetteGraphic
import com.hairline.tracker.ui.components.GlassCard
import com.hairline.tracker.ui.theme.TealAccent
import java.io.File
import kotlin.math.roundToInt

@Composable
fun CompareScreen(
    uiState: HairlineUiState,
    onDeletePhoto: (PhotoEntry) -> Unit
) {
    var selectedAngle by remember { mutableStateOf(PhotoAngle.FRONT_HAIRLINE) }
    val anglePhotos = uiState.photosForAngle(selectedAngle)

    var beforeIndex by remember(selectedAngle, anglePhotos.size) { mutableIntStateOf(0) }
    var afterIndex by remember(selectedAngle, anglePhotos.size) {
        mutableIntStateOf((anglePhotos.size - 1).coerceAtLeast(0))
    }
    var useSliderMode by remember { mutableStateOf(false) }
    var sliderFraction by remember { mutableFloatStateOf(0.5f) }
    var photoToDelete by remember { mutableStateOf<PhotoEntry?>(null) }
    var previewPhoto by remember { mutableStateOf<PhotoEntry?>(null) }

    photoToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { photoToDelete = null },
            title = { Text("Delete Photo?") },
            text = { Text("Remove this ${target.photoAngle.displayName} photo from ${DateUtils.formatDisplayDate(target.dateKey)}?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeletePhoto(target)
                    photoToDelete = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { photoToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    previewPhoto?.let { photo ->
        Dialog(onDismissRequest = { previewPhoto = null }) {
            GlassCard(cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${photo.photoAngle.displayName} • ${DateUtils.formatDisplayDate(photo.dateKey)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                        IconButton(onClick = { previewPhoto = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    AsyncImage(
                        model = File(photo.filePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.78f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Compare",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track hairline & density recovery over time",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Angle filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PhotoAngle.entries.forEach { angle ->
                    val count = uiState.photosForAngle(angle).size
                    FilterChip(
                        selected = selectedAngle == angle,
                        onClick = { selectedAngle = angle },
                        label = { Text("${angle.shortName} ($count)") }
                    )
                }
            }
        }

        if (anglePhotos.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AngleSilhouetteGraphic(
                            angle = selectedAngle,
                            modifier = Modifier.size(92.dp)
                        )
                        Text(
                            text = "No ${selectedAngle.displayName} photos yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Capture at least 2 photos from this angle to unlock side-by-side and split-slider comparisons.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            val beforePhoto = anglePhotos.getOrElse(beforeIndex) { anglePhotos.first() }
            val afterPhoto = anglePhotos.getOrElse(afterIndex) { anglePhotos.last() }

            if (anglePhotos.size >= 2) {
                // Sleek Pill Mode Toggle
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ModePill(
                                text = "Side-by-Side",
                                selected = !useSliderMode,
                                onClick = { useSliderMode = false },
                                modifier = Modifier.weight(1f)
                            )
                            ModePill(
                                text = "Split Slider",
                                selected = useSliderMode,
                                onClick = { useSliderMode = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Date selectors + Days Delta
                item {
                    val daysDiff = DateUtils.daysBetween(beforePhoto.dateKey, afterPhoto.dateKey)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PhotoDatePicker(
                            label = "Before",
                            photos = anglePhotos,
                            selectedIndex = beforeIndex,
                            onSelect = { beforeIndex = it },
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (daysDiff >= 0) "+${daysDiff}d" else "${daysDiff}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        PhotoDatePicker(
                            label = "After",
                            photos = anglePhotos,
                            selectedIndex = afterIndex,
                            onSelect = { afterIndex = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Comparison view
                item {
                    if (!useSliderMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ComparisonPhotoCard(
                                label = "Before",
                                dateText = DateUtils.formatShortDate(beforePhoto.dateKey),
                                filePath = beforePhoto.filePath,
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonPhotoCard(
                                label = "After",
                                dateText = DateUtils.formatShortDate(afterPhoto.dateKey),
                                filePath = afterPhoto.filePath,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        SplitSliderComparison(
                            beforePhoto = beforePhoto,
                            afterPhoto = afterPhoto,
                            sliderFraction = sliderFraction,
                            onSliderChange = { sliderFraction = it }
                        )
                    }
                }
            } else {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Column {
                                Text(
                                    text = "Baseline Saved • ${DateUtils.formatDisplayDate(beforePhoto.dateKey)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Take one more ${selectedAngle.displayName} photo on another day to compare.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Filmstrip Timeline
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${selectedAngle.displayName} Timeline (${anglePhotos.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(anglePhotos.reversed(), key = { it.id }) { photo ->
                            GlassCard(
                                cornerRadius = 18.dp,
                                modifier = Modifier
                                    .width(138.dp)
                                    .clickable { previewPhoto = photo }
                            ) {
                                Column {
                                    Box {
                                        AsyncImage(
                                            model = File(photo.filePath),
                                            contentDescription = photo.dateKey,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(152.dp)
                                                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                        )
                                        IconButton(
                                            onClick = { photoToDelete = photo },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(28.dp)
                                                .background(Color.Black.copy(alpha = 0.58f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = DateUtils.formatDisplayDate(photo.dateKey),
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

@Composable
private fun PhotoDatePicker(
    label: String,
    photos: List<PhotoEntry>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = photos.getOrNull(selectedIndex)

    Box(modifier = modifier) {
        GlassCard(
            cornerRadius = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = selected?.let { DateUtils.formatShortDate(it.dateKey) } ?: "-",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            photos.forEachIndexed { index, photo ->
                DropdownMenuItem(
                    text = { Text("#${index + 1} • ${DateUtils.formatDisplayDate(photo.dateKey)}") },
                    onClick = {
                        onSelect(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ComparisonPhotoCard(
    label: String,
    dateText: String,
    filePath: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 20.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.76f)
                .clip(RoundedCornerShape(20.dp))
        ) {
            AsyncImage(
                model = File(filePath),
                contentDescription = "$label $dateText",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = label.uppercase(),
                    color = TealAccent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateText,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SplitSliderComparison(
    beforePhoto: PhotoEntry,
    afterPhoto: PhotoEntry,
    sliderFraction: Float,
    onSliderChange: (Float) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
                    onSliderChange(fraction)
                }
            }
    ) {
        val totalWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val splitWidthDp = maxWidth * sliderFraction

        AsyncImage(
            model = File(afterPhoto.filePath),
            contentDescription = "After photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .width(splitWidthDp)
                .fillMaxHeight()
                .clipToBounds()
        ) {
            AsyncImage(
                model = File(beforePhoto.filePath),
                contentDescription = "Before photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(this@BoxWithConstraints.maxWidth)
                    .fillMaxHeight()
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset((totalWidthPx * sliderFraction).roundToInt() - 2, 0) }
                .width(3.dp)
                .fillMaxHeight()
                .background(TealAccent)
        )

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (totalWidthPx * sliderFraction).roundToInt() - 44,
                        y = (this@BoxWithConstraints.constraints.maxHeight / 2) - 44
                    )
                }
                .size(40.dp)
                .clip(CircleShape)
                .background(TealAccent)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = "Drag to compare",
                tint = Color(0xFF042622),
                modifier = Modifier.size(22.dp)
            )
        }

        Surface(
            color = Color.Black.copy(alpha = 0.65f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = "Before • ${DateUtils.formatShortDate(beforePhoto.dateKey)}",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Surface(
            color = Color.Black.copy(alpha = 0.65f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Text(
                text = "After • ${DateUtils.formatShortDate(afterPhoto.dateKey)}",
                color = TealAccent,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
