package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLevel
import com.example.data.BiologicalSex
import com.example.data.DayWorkout
import com.example.data.FitnessGoal
import com.example.data.GymData
import com.example.data.GymStatus
import com.example.data.GymTab
import com.example.data.HeightUnit
import com.example.data.PreferencesRepository
import com.example.data.StoredBodyProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt

data class BmiSummary(
    val bmi: Float,
    val category: String,
    val advice: String,
    val minHealthyKg: Int,
    val maxHealthyKg: Int,
    val tdeeCalories: Int,
    val targetCalories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
)

data class GymUiState(
    val selectedTab: GymTab = GymTab.HOME,
    val todayIndex: Int = GymData.currentDayIndex(),
    val selectedDayIndex: Int = GymData.currentDayIndex(),
    val gymStatus: GymStatus = GymData.currentGymStatus(),
    val completedExerciseIds: Set<String> = emptySet(),
    val expandedExerciseId: String? = null,
    val restTimerTotalSec: Int = 60,
    val restTimerRemainingSec: Int = 60,
    val isRestTimerRunning: Boolean = false,
    val activeRestExerciseName: String? = null,
    val bodyProfile: StoredBodyProfile = StoredBodyProfile(),
    val bmiSummary: BmiSummary = calculateBmiSummary(StoredBodyProfile()),
    val waterTargetGlasses: Int = 12,
) {
    val selectedDayWorkout: DayWorkout
        get() = GymData.weeklySchedule[selectedDayIndex.coerceIn(0, 6)]

    val todayWorkout: DayWorkout
        get() = GymData.weeklySchedule[todayIndex.coerceIn(0, 6)]

    fun completedCountForDay(day: DayWorkout): Int =
        day.exercises.count { it.id in completedExerciseIds }
}

sealed interface GymUiEvent {
    data object RestTimerFinished : GymUiEvent
    data class ShowMessage(val message: String) : GymUiEvent
}

fun calculateBmiSummary(profile: StoredBodyProfile): BmiSummary {
    val heightMeters = (profile.heightCm / 100f).coerceAtLeast(1.2f)
    val bmi = profile.weightKg / heightMeters.pow(2)

    val (category, advice) = when {
        bmi < 18.5f -> "Underweight" to "Focus on progressive compound lifts and a steady calorie surplus with protein-rich meals."
        bmi < 25f -> "Healthy" to "Strong baseline! Build lean muscle or tighten conditioning with the 7-day Pandey Gym split."
        bmi < 30f -> "Overweight" to "Pair 6 days of lifting with treadmill cardio intervals and a moderate daily deficit."
        else -> "Obese" to "Prioritize low-impact incline walking, consistent strength sessions, and Coach Arvind's guidance."
    }

    val minHealthyKg = (18.5f * heightMeters.pow(2)).roundToInt()
    val maxHealthyKg = (24.9f * heightMeters.pow(2)).roundToInt()

    // Mifflin-St Jeor equation
    val bmr = (10f * profile.weightKg) + (6.25f * profile.heightCm) - (5f * profile.age) + profile.sex.bmrOffset
    val tdee = (bmr * profile.activityLevel.multiplier).roundToInt().coerceAtLeast(1400)
    val targetCalories = (tdee + profile.goal.calorieDelta).coerceAtLeast(1250)

    val proteinGrams = (profile.weightKg * profile.goal.proteinPerKg).roundToInt()
    val fatGrams = ((targetCalories * 0.25f) / 9f).roundToInt()
    val remainingCalories = (targetCalories - (proteinGrams * 4) - (fatGrams * 9)).coerceAtLeast(200)
    val carbsGrams = (remainingCalories / 4f).roundToInt()

    return BmiSummary(
        bmi = (bmi * 10f).roundToInt() / 10f,
        category = category,
        advice = advice,
        minHealthyKg = minHealthyKg,
        maxHealthyKg = maxHealthyKg,
        tdeeCalories = tdee,
        targetCalories = targetCalories,
        proteinGrams = proteinGrams,
        carbsGrams = carbsGrams,
        fatGrams = fatGrams,
    )
}

class GymViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GymUiState())
    val uiState: StateFlow<GymUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<GymUiEvent>()
    val events: SharedFlow<GymUiEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.profileFlow.collect { stored ->
                _uiState.update { state ->
                    state.copy(
                        bodyProfile = stored,
                        bmiSummary = calculateBmiSummary(stored),
                    )
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _uiState.update {
                    it.copy(
                        todayIndex = GymData.currentDayIndex(),
                        gymStatus = GymData.currentGymStatus(),
                    )
                }
            }
        }
    }

    fun selectTab(tab: GymTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openTodayWorkout() {
        _uiState.update {
            it.copy(
                selectedDayIndex = it.todayIndex,
                selectedTab = GymTab.SCHEDULE,
            )
        }
    }

    fun selectDay(dayIndex: Int) {
        _uiState.update {
            it.copy(
                selectedDayIndex = dayIndex.coerceIn(0, 6),
                expandedExerciseId = null,
            )
        }
    }

    fun toggleExerciseExpanded(exerciseId: String) {
        _uiState.update {
            it.copy(expandedExerciseId = if (it.expandedExerciseId == exerciseId) null else exerciseId)
        }
    }

    fun toggleExerciseCompleted(exerciseId: String, restSeconds: Int, exerciseName: String) {
        var justCompleted = false
        _uiState.update { state ->
            val updated = state.completedExerciseIds.toMutableSet()
            if (exerciseId in updated) {
                updated.remove(exerciseId)
            } else {
                updated.add(exerciseId)
                justCompleted = true
            }
            state.copy(completedExerciseIds = updated)
        }
        if (justCompleted && restSeconds > 0) {
            startRestTimer(restSeconds, exerciseName)
        }
    }

    fun resetSelectedDaySession() {
        val ids = _uiState.value.selectedDayWorkout.exercises.map { it.id }.toSet()
        _uiState.update { it.copy(completedExerciseIds = it.completedExerciseIds - ids) }
    }

    fun startRestTimer(seconds: Int, exerciseName: String? = null) {
        timerJob?.cancel()
        val safeSec = seconds.coerceIn(15, 300)
        _uiState.update {
            it.copy(
                restTimerTotalSec = safeSec,
                restTimerRemainingSec = safeSec,
                isRestTimerRunning = true,
                activeRestExerciseName = exerciseName,
            )
        }
        resumeTimerLoop()
    }

    fun toggleTimerPauseResume() {
        val state = _uiState.value
        if (state.isRestTimerRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(isRestTimerRunning = false) }
        } else {
            val restartFrom = if (state.restTimerRemainingSec <= 0) state.restTimerTotalSec else state.restTimerRemainingSec
            _uiState.update { it.copy(restTimerRemainingSec = restartFrom, isRestTimerRunning = true) }
            resumeTimerLoop()
        }
    }

    fun adjustTimerSeconds(deltaSeconds: Int) {
        _uiState.update { state ->
            val newRemaining = (state.restTimerRemainingSec + deltaSeconds).coerceIn(15, 300)
            val newTotal = maxOf(state.restTimerTotalSec, newRemaining)
            state.copy(
                restTimerTotalSec = newTotal,
                restTimerRemainingSec = newRemaining,
            )
        }
    }

    fun resetRestTimer() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                isRestTimerRunning = false,
                restTimerRemainingSec = it.restTimerTotalSec,
                activeRestExerciseName = null,
            )
        }
    }

    private fun resumeTimerLoop() {
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRestTimerRunning && _uiState.value.restTimerRemainingSec > 0) {
                delay(1000L)
                _uiState.update { state ->
                    val next = (state.restTimerRemainingSec - 1).coerceAtLeast(0)
                    state.copy(
                        restTimerRemainingSec = next,
                        isRestTimerRunning = next > 0,
                    )
                }
            }
            if (_uiState.value.restTimerRemainingSec == 0) {
                _events.emit(GymUiEvent.RestTimerFinished)
            }
        }
    }

    fun updateHeightCm(cm: Float) {
        updateProfile { it.copy(heightCm = cm.coerceIn(130f, 220f)) }
    }

    fun updateWeightKg(kg: Float) {
        updateProfile { it.copy(weightKg = kg.coerceIn(35f, 160f)) }
    }

    fun updateAge(age: Int) {
        updateProfile { it.copy(age = age.coerceIn(14, 80)) }
    }

    fun updateSex(sex: BiologicalSex) {
        updateProfile { it.copy(sex = sex) }
    }

    fun updateGoal(goal: FitnessGoal) {
        updateProfile { it.copy(goal = goal) }
    }

    fun updateActivityLevel(level: ActivityLevel) {
        updateProfile { it.copy(activityLevel = level) }
    }

    fun updateHeightUnit(unit: HeightUnit) {
        updateProfile { it.copy(heightUnit = unit) }
    }

    fun incrementWater() {
        val next = (_uiState.value.bodyProfile.waterGlassesToday + 1).coerceAtMost(16)
        _uiState.update { it.copy(bodyProfile = it.bodyProfile.copy(waterGlassesToday = next)) }
        viewModelScope.launch { preferencesRepository.saveWaterGlasses(next) }
    }

    fun decrementWater() {
        val next = (_uiState.value.bodyProfile.waterGlassesToday - 1).coerceAtLeast(0)
        _uiState.update { it.copy(bodyProfile = it.bodyProfile.copy(waterGlassesToday = next)) }
        viewModelScope.launch { preferencesRepository.saveWaterGlasses(next) }
    }

    fun saveProfileFeedback() {
        viewModelScope.launch {
            preferencesRepository.saveProfile(_uiState.value.bodyProfile)
            _events.emit(GymUiEvent.ShowMessage("Body profile saved on this device"))
        }
    }

    private fun updateProfile(transform: (StoredBodyProfile) -> StoredBodyProfile) {
        val updated = transform(_uiState.value.bodyProfile)
        _uiState.update {
            it.copy(
                bodyProfile = updated,
                bmiSummary = calculateBmiSummary(updated),
            )
        }
        viewModelScope.launch {
            preferencesRepository.saveProfile(updated)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
