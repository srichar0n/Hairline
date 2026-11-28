package com.hairline.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hairline.tracker.data.PhotoAngle
import com.hairline.tracker.ui.HairlineViewModel
import com.hairline.tracker.ui.screens.CameraScreen
import com.hairline.tracker.ui.screens.CompareScreen
import com.hairline.tracker.ui.screens.HomeScreen
import com.hairline.tracker.ui.screens.LogScreen
import com.hairline.tracker.ui.screens.OnboardingScreen
import com.hairline.tracker.ui.screens.ScaleScreen
import com.hairline.tracker.ui.screens.SplashLoadingScreen
import com.hairline.tracker.ui.theme.HairlineTheme

enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    CAPTURE("Capture", Icons.Default.CameraAlt),
    COMPARE("Compare", Icons.Default.Compare),
    SCALE("Scale", Icons.Default.Analytics),
    LOG("Log", Icons.Default.EditCalendar)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HairlineTheme {
                HairlineMainApp()
            }
        }
    }
}

@Composable
fun HairlineMainApp(viewModel: HairlineViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var cameraAngle by remember { mutableStateOf(PhotoAngle.FRONT_HAIRLINE) }
    val haptic = LocalHapticFeedback.current

    if (showSplash) {
        SplashLoadingScreen(onFinished = { showSplash = false })
        return
    }

    if (!uiState.onboardingCompleted) {
        OnboardingScreen(
            preferredDays = uiState.preferredScanDays,
            onTogglePreferredDay = { day -> viewModel.togglePreferredScanDay(day) },
            onComplete = { focusArea, reminders ->
                viewModel.completeOnboarding(focusArea, reminders)
            }
        )
        return
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (currentTab == AppTab.CAPTURE) Modifier
                    else Modifier.statusBarsPadding()
                )
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        uiState = uiState,
                        onOpenCamera = { angle ->
                            cameraAngle = angle
                            currentTab = AppTab.CAPTURE
                        },
                        onOpenCompare = { currentTab = AppTab.COMPARE },
                        onOpenScale = { currentTab = AppTab.SCALE },
                        onToggleTreatment = { id -> viewModel.toggleTreatment(id) },
                        onTogglePreferredDay = { day -> viewModel.togglePreferredScanDay(day) },
                        onToggleReminders = { enabled -> viewModel.setRemindersEnabled(enabled) },
                        onSaveUserName = { name -> viewModel.updateUserName(name) }
                    )

                    AppTab.CAPTURE -> CameraScreen(
                        uiState = uiState,
                        initialAngle = cameraAngle,
                        createOutputFile = { angle, ts -> viewModel.createPhotoOutputFile(angle, ts) },
                        onPhotoSaved = { angle, file, note, ts ->
                            viewModel.saveCapturedPhoto(angle, file, note = note, timestamp = ts)
                        }
                    )

                    AppTab.COMPARE -> CompareScreen(
                        uiState = uiState,
                        onDeletePhoto = { entry -> viewModel.deletePhoto(entry) }
                    )

                    AppTab.SCALE -> ScaleScreen(
                        uiState = uiState,
                        onAnalyzePhotos = { scaleType -> viewModel.analyzeLatestPhotos(scaleType) },
                        onSaveStage = { stageId -> viewModel.saveScaleStage(stageId) },
                        onOpenCamera = { angle ->
                            cameraAngle = angle
                            currentTab = AppTab.CAPTURE
                        }
                    )

                    AppTab.LOG -> LogScreen(
                        uiState = uiState,
                        onToggleTreatment = { id, dateKey -> viewModel.toggleTreatment(id, dateKey) },
                        onAddTreatment = { name, dosage, freq ->
                            viewModel.addTreatment(name, dosage, freq)
                        },
                        onArchiveTreatment = { item -> viewModel.archiveTreatment(item) },
                        onSaveMetrics = { shedding, comfort, notes, dateKey ->
                            viewModel.updateDailyMetrics(shedding, comfort, notes, dateKey)
                        }
                    )
                }
            }

            // Floating Pill Bottom Navigation
            FloatingPillNavBar(
                currentTab = currentTab,
                onSelect = { tab ->
                    if (tab != currentTab) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentTab = tab
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun FloatingPillNavBar(
    currentTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val pillBg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    animationSpec = tween(220),
                    label = "pillBg"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "iconScale"
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = pillBg,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelect(tab) }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(21.dp)
                                .scale(iconScale)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
