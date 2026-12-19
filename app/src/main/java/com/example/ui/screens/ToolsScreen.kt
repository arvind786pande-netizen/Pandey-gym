package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityLevel
import com.example.data.BiologicalSex
import com.example.data.FitnessGoal
import com.example.data.HeightUnit
import com.example.ui.GymUiState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonClosed
import com.example.ui.theme.EmeraldOpen
import com.example.ui.theme.EmberGlow
import com.example.ui.theme.SkyHydration
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ToolsScreen(
    uiState: GymUiState,
    onHeightChange: (Float) -> Unit,
    onWeightChange: (Float) -> Unit,
    onAgeChange: (Int) -> Unit,
    onSexChange: (BiologicalSex) -> Unit,
    onGoalChange: (FitnessGoal) -> Unit,
    onActivityChange: (ActivityLevel) -> Unit,
    onHeightUnitChange: (HeightUnit) -> Unit,
    onSaveProfile: () -> Unit,
    onIncrementWater: () -> Unit,
    onDecrementWater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.bodyProfile
    val bmiSummary = uiState.bmiSummary
    val categoryColor = when (bmiSummary.category) {
        "Underweight" -> SkyHydration
        "Healthy" -> EmeraldOpen
        "Overweight" -> AmberWarning
        else -> CrimsonClosed
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            SectionHeader(
                eyebrow = stringResource(R.string.section_bmi_calculator),
                title = "Body & Fuel Lab",
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        // BMI Gauge Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, categoryColor.copy(alpha = 0.4f)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BmiGaugeArc(
                        bmi = bmiSummary.bmi,
                        indicatorColor = categoryColor,
                    )
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = categoryColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = bmiSummary.category.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelMedium,
                            color = categoryColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                    Text(
                        text = "Healthy range for your height: ${bmiSummary.minHealthyKg}–${bmiSummary.maxHealthyKg} kg",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = bmiSummary.advice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Body Inputs Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Sex & Height Unit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                        ) {
                            BiologicalSex.entries.forEach { sex ->
                                val selected = profile.sex == sex
                                Surface(
                                    onClick = { onSexChange(sex) },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(40.dp)
                                        .testTag("sex_${sex.name.lowercase(Locale.US)}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = sex.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                        ) {
                            HeightUnit.entries.forEach { unit ->
                                val selected = profile.heightUnit == unit
                                Surface(
                                    onClick = { onHeightUnitChange(unit) },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(40.dp)
                                        .testTag("unit_${unit.name.lowercase(Locale.US)}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (unit == HeightUnit.CM) "cm" else "ft·in",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) ChampionshipGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Height Slider
                    val heightLabel = if (profile.heightUnit == HeightUnit.CM) {
                        "${profile.heightCm.roundToInt()} cm"
                    } else {
                        val totalInches = (profile.heightCm / 2.54f).roundToInt()
                        "${totalInches / 12}' ${totalInches % 12}\""
                    }
                    MetricSliderRow(
                        label = "HEIGHT",
                        valueText = heightLabel,
                        value = profile.heightCm,
                        valueRange = 135f..215f,
                        onValueChange = onHeightChange,
                        testTag = "bmi_height_slider",
                    )

                    // Weight Slider
                    MetricSliderRow(
                        label = "WEIGHT",
                        valueText = "${profile.weightKg.roundToInt()} kg",
                        value = profile.weightKg,
                        valueRange = 38f..150f,
                        onValueChange = onWeightChange,
                        testTag = "bmi_weight_slider",
                    )

                    // Age Slider
                    MetricSliderRow(
                        label = "AGE",
                        valueText = "${profile.age} yrs",
                        value = profile.age.toFloat(),
                        valueRange = 14f..75f,
                        onValueChange = { onAgeChange(it.roundToInt()) },
                        testTag = "bmi_age_slider",
                    )

                    // Activity Level
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "WEEKLY TRAINING",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActivityLevel.entries.forEach { level ->
                                val selected = profile.activityLevel == level
                                Surface(
                                    onClick = { onActivityChange(level) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("activity_${level.name.lowercase(Locale.US)}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = level.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) EmberGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Goal Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "GOAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FitnessGoal.entries.forEach { goal ->
                                val selected = profile.goal == goal
                                Surface(
                                    onClick = { onGoalChange(goal) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("goal_${goal.name.lowercase(Locale.US)}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = goal.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onSaveProfile,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_calculate_bmi))
                    }
                }
            }
        }

        // Daily Fuel & Macros Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column {
                            Text(
                                text = "DAILY FUEL TARGET",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${bmiSummary.targetCalories} kcal",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "Maint. ${bmiSummary.tdeeCalories} kcal",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = profile.goal.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Ratio Bar
                    val totalGrams = (bmiSummary.proteinGrams + bmiSummary.carbsGrams + bmiSummary.fatGrams).coerceAtLeast(1).toFloat()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(bmiSummary.proteinGrams / totalGrams)
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Box(
                            modifier = Modifier
                                .weight(bmiSummary.carbsGrams / totalGrams)
                                .fillMaxSize()
                                .background(ChampionshipGold),
                        )
                        Box(
                            modifier = Modifier
                                .weight(bmiSummary.fatGrams / totalGrams)
                                .fillMaxSize()
                                .background(EmeraldOpen),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MacroBox("PROTEIN", "${bmiSummary.proteinGrams}g", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        MacroBox("CARBS", "${bmiSummary.carbsGrams}g", ChampionshipGold, Modifier.weight(1f))
                        MacroBox("FATS", "${bmiSummary.fatGrams}g", EmeraldOpen, Modifier.weight(1f))
                    }
                }
            }
        }

        // Daily Hydration Tracker
        item {
            val waterLiters = (profile.waterGlassesToday * 250) / 1000f
            val waterProgress = (profile.waterGlassesToday.toFloat() / uiState.waterTargetGlasses).coerceIn(0f, 1f)
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, SkyHydration.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = SkyHydration,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "DAILY HYDRATION",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyHydration,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2f L / 3.00 L (%d glasses)", waterLiters, profile.waterGlassesToday),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilledTonalIconButton(
                                onClick = onDecrementWater,
                                modifier = Modifier.testTag("water_minus_button"),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Remove water glass")
                            }
                            FilledTonalIconButton(
                                onClick = onIncrementWater,
                                modifier = Modifier.testTag("water_plus_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add water glass")
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SkyHydration,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun BmiGaugeArc(
    bmi: Float,
    indicatorColor: Color,
) {
    val clamped = bmi.coerceIn(14f, 38f)
    val targetFraction = (clamped - 14f) / (38f - 14f)
    val fraction by animateFloatAsState(targetValue = targetFraction, label = "bmi_needle")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(
            modifier = Modifier
                .width(260.dp)
                .height(140.dp),
        ) {
            val stroke = 16.dp.toPx()
            val arcDiameter = size.width - stroke
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            val arcSize = Size(arcDiameter, arcDiameter)

            val segments = listOf(
                Triple(180f, 40f, SkyHydration),
                Triple(222f, 52f, EmeraldOpen),
                Triple(276f, 40f, AmberWarning),
                Triple(318f, 42f, CrimsonClosed),
            )
            segments.forEach { (start, sweep, color) ->
                drawArc(
                    color = color.copy(alpha = 0.85f),
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }

            // Indicator dot along arc
            val angleDeg = 180f + (fraction * 180f)
            val angleRad = angleDeg * (PI / 180.0)
            val radius = arcDiameter / 2f
            val center = Offset(size.width / 2f, topLeft.y + radius)
            val markerX = center.x + (radius * cos(angleRad)).toFloat()
            val markerY = center.y + (radius * sin(angleRad)).toFloat()
            drawCircle(color = Color.White, radius = 11.dp.toPx(), center = Offset(markerX, markerY))
            drawCircle(color = indicatorColor, radius = 7.dp.toPx(), center = Offset(markerX, markerY))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 14.dp),
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", bmi),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "BODY MASS INDEX",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetricSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun MacroBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
