package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GymTab
import com.example.ui.GymUiEvent
import com.example.ui.GymViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.PandeyGymTheme
import com.example.util.GymIntents
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: GymViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            PandeyGymTheme {
                PandeyGymApp(viewModel = viewModel)
            }
        }
    }
}

private fun GymTab.icon(selected: Boolean): ImageVector = when (this) {
    GymTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    GymTab.SCHEDULE -> if (selected) Icons.Rounded.FitnessCenter else Icons.Outlined.FitnessCenter
    GymTab.TOOLS -> if (selected) Icons.Rounded.MonitorWeight else Icons.Outlined.MonitorWeight
    GymTab.PLANS -> if (selected) Icons.Rounded.WorkspacePremium else Icons.Outlined.WorkspacePremium
}

@Composable
private fun PandeyGymApp(viewModel: GymViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Return to Home tab on back press from secondary tabs
    BackHandler(enabled = uiState.selectedTab != GymTab.HOME) {
        viewModel.selectTab(GymTab.HOME)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                GymUiEvent.RestTimerFinished -> {
                    GymIntents.vibrateTimerComplete(context)
                    snackbarHostState.showSnackbar("Rest complete — hit your next set!")
                }
                is GymUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        actionColor = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        GymTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase(Locale.US)}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        GymTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("rail_${tab.name.lowercase(Locale.US)}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = uiState.selectedTab,
                        animationSpec = tween(durationMillis = 200),
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            GymTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onOpenTodayWorkout = viewModel::openTodayWorkout,
                                onOpenPlans = { viewModel.selectTab(GymTab.PLANS) },
                                onOpenTools = { viewModel.selectTab(GymTab.TOOLS) },
                            )
                            GymTab.SCHEDULE -> ScheduleScreen(
                                uiState = uiState,
                                onSelectDay = viewModel::selectDay,
                                onToggleExerciseCompleted = { exercise ->
                                    viewModel.toggleExerciseCompleted(
                                        exerciseId = exercise.id,
                                        restSeconds = exercise.restSeconds,
                                        exerciseName = exercise.name,
                                    )
                                },
                                onToggleExerciseExpanded = viewModel::toggleExerciseExpanded,
                                onResetDay = viewModel::resetSelectedDaySession,
                                onStartTimerPreset = { sec -> viewModel.startRestTimer(sec) },
                                onToggleTimerPause = viewModel::toggleTimerPauseResume,
                                onAdjustTimer = viewModel::adjustTimerSeconds,
                                onResetTimer = viewModel::resetRestTimer,
                            )
                            GymTab.TOOLS -> ToolsScreen(
                                uiState = uiState,
                                onHeightChange = viewModel::updateHeightCm,
                                onWeightChange = viewModel::updateWeightKg,
                                onAgeChange = viewModel::updateAge,
                                onSexChange = viewModel::updateSex,
                                onGoalChange = viewModel::updateGoal,
                                onActivityChange = viewModel::updateActivityLevel,
                                onHeightUnitChange = viewModel::updateHeightUnit,
                                onSaveProfile = viewModel::saveProfileFeedback,
                                onIncrementWater = viewModel::incrementWater,
                                onDecrementWater = viewModel::decrementWater,
                            )
                            GymTab.PLANS -> PlansScreen(uiState = uiState)
                        }
                    }
                }
            }
        }
    }
}
