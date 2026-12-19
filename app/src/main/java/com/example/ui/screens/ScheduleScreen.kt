package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExerciseItem
import com.example.data.GymData
import com.example.data.WorkoutZone
import com.example.ui.GymUiState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.EmeraldOpen
import com.example.ui.theme.EmberGlow
import com.example.ui.theme.ObsidianBackground
import java.util.Locale

@Composable
fun ScheduleScreen(
    uiState: GymUiState,
    onSelectDay: (Int) -> Unit,
    onToggleExerciseCompleted: (ExerciseItem) -> Unit,
    onToggleExerciseExpanded: (String) -> Unit,
    onResetDay: () -> Unit,
    onStartTimerPreset: (Int) -> Unit,
    onToggleTimerPause: () -> Unit,
    onAdjustTimer: (Int) -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedDay = uiState.selectedDayWorkout
    val completedCount = uiState.completedCountForDay(selectedDay)
    val dayProgress = if (selectedDay.exercises.isEmpty()) 0f else completedCount.toFloat() / selectedDay.exercises.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            SectionHeader(
                eyebrow = stringResource(R.string.section_weekly_split),
                title = "Training Schedule",
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp),
                trailing = {
                    if (completedCount > 0) {
                        TextButton(
                            onClick = onResetDay,
                            modifier = Modifier.testTag("reset_day_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(R.string.action_reset_session))
                        }
                    }
                },
            )
        }

        // 7-Day Selector Strip
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(GymData.weeklySchedule, key = { it.dayIndex }) { day ->
                    val isSelected = day.dayIndex == uiState.selectedDayIndex
                    val isToday = day.dayIndex == uiState.todayIndex
                    val doneCount = uiState.completedCountForDay(day)
                    val allDone = doneCount == day.exercises.size

                    Surface(
                        onClick = { onSelectDay(day.dayIndex) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isToday -> ChampionshipGold.copy(alpha = 0.7f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .width(66.dp)
                            .height(74.dp)
                            .testTag("day_chip_${day.shortDay.lowercase(Locale.US)}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = day.shortDay,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = day.muscleGroup.take(6).uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        color = when {
                                            allDone -> EmeraldOpen
                                            isToday -> if (isSelected) Color.White else ChampionshipGold
                                            else -> Color.Transparent
                                        },
                                        shape = CircleShape,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        // Day Hero Card
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                val imageRes = if (selectedDay.zone == WorkoutZone.CARDIO) {
                    R.drawable.img_workout_cardio_1797650184102
                } else {
                    R.drawable.img_workout_strength_1797650184651
                }
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = stringResource(
                        if (selectedDay.zone == WorkoutZone.CARDIO) R.string.cd_cardio_banner else R.string.cd_strength_banner,
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBackground.copy(alpha = 0.94f),
                                    ObsidianBackground.copy(alpha = 0.65f),
                                    Color.Black.copy(alpha = 0.35f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Text(
                                text = selectedDay.fullDay.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                        ) {
                            Text(
                                text = "${selectedDay.intensity} • ${selectedDay.durationMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Column {
                        Text(
                            text = selectedDay.muscleGroup.uppercase(Locale.US),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                        )
                        Text(
                            text = selectedDay.focusTagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LinearProgressIndicator(
                                progress = { dayProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = EmeraldOpen,
                                trackColor = Color.White.copy(alpha = 0.25f),
                                strokeCap = StrokeCap.Round,
                            )
                            Text(
                                text = "$completedCount/${selectedDay.exercises.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        // Rest Timer Card
        item {
            RestTimerCard(
                totalSec = uiState.restTimerTotalSec,
                remainingSec = uiState.restTimerRemainingSec,
                isRunning = uiState.isRestTimerRunning,
                activeExerciseName = uiState.activeRestExerciseName,
                onStartPreset = onStartTimerPreset,
                onTogglePause = onToggleTimerPause,
                onAdjust = onAdjustTimer,
                onReset = onResetTimer,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp),
            )
        }

        // Warmup Tip
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ChampionshipGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Warm-up: ${selectedDay.warmupNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Exercise List
        items(selectedDay.exercises, key = { it.id }) { exercise ->
            val isDone = exercise.id in uiState.completedExerciseIds
            val isExpanded = uiState.expandedExerciseId == exercise.id
            ExerciseCard(
                exercise = exercise,
                isCompleted = isDone,
                isExpanded = isExpanded,
                onToggleDone = { onToggleExerciseCompleted(exercise) },
                onToggleExpand = { onToggleExerciseExpanded(exercise.id) },
                onStartRest = { onStartTimerPreset(exercise.restSeconds) },
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp),
            )
        }

        // Pro Tips Section
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionHeader(
                    eyebrow = stringResource(R.string.section_pro_tips),
                    title = "Train Smart & Recover",
                )
                GymData.proTips.forEach { tip ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = tip.accent.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmberGlow,
                            )
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = tip.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun RestTimerCard(
    totalSec: Int,
    remainingSec: Int,
    isRunning: Boolean,
    activeExerciseName: String?,
    onStartPreset: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onAdjust: (Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progressTarget = if (totalSec <= 0) 0f else remainingSec.toFloat() / totalSec.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "rest_progress")
    val ringColor = if (isRunning) MaterialTheme.colorScheme.primary else ChampionshipGold
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val minutes = remainingSec / 60
    val seconds = remainingSec % 60

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (isRunning) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 6.dp.toPx()
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%d:%02d", minutes, seconds),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "REST TIMER",
                        style = MaterialTheme.typography.labelMedium,
                        color = ringColor,
                    )
                    Text(
                        text = activeExerciseName ?: if (remainingSec == 0) "Rest complete — next set!" else "Stay crisp between sets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { onAdjust(-15) },
                            modifier = Modifier.testTag("timer_minus_15_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Subtract 15 seconds",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Button(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("timer_play_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isRunning) "Pause" else "Start",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        IconButton(
                            onClick = { onAdjust(15) },
                            modifier = Modifier.testTag("timer_plus_15_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add 15 seconds",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("timer_reset_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset timer",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(45, 60, 90, 120).forEach { sec ->
                    Surface(
                        onClick = { onStartPreset(sec) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (totalSec == sec) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .testTag("timer_preset_${sec}s"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${sec}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (totalSec == sec) EmberGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: ExerciseItem,
    isCompleted: Boolean,
    isExpanded: Boolean,
    onToggleDone: () -> Unit,
    onToggleExpand: () -> Unit,
    onStartRest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isCompleted) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.32f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) EmeraldOpen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 48dp accessible completion checkbox target
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleDone)
                        .testTag("exercise_check_${exercise.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                color = if (isCompleted) EmeraldOpen else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Completed",
                                tint = Color(0xFF002112),
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(MaterialTheme.colorScheme.outline, CircleShape),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCompleted) EmeraldOpen else MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${exercise.sets} sets × ${exercise.reps}  •  Rest ${exercise.restSeconds}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse details" else "Expand form cue",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 6.dp),
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "EQUIPMENT: ${exercise.equipment.uppercase(Locale.US)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ChampionshipGold,
                    )
                    Text(
                        text = exercise.formCue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(
                        onClick = onStartRest,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("exercise_rest_${exercise.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Start ${exercise.restSeconds}s rest timer")
                    }
                }
            }
        }
    }
}
