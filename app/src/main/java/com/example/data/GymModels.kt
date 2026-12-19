package com.example.data

enum class GymTab(val labelRes: Int) {
    HOME(com.example.R.string.nav_home),
    SCHEDULE(com.example.R.string.nav_schedule),
    TOOLS(com.example.R.string.nav_tools),
    PLANS(com.example.R.string.nav_plans),
}

enum class WorkoutZone { STRENGTH, CARDIO }

data class ExerciseItem(
    val id: String,
    val name: String,
    val sets: String,
    val reps: String,
    val restSeconds: Int,
    val equipment: String,
    val formCue: String,
)

data class DayWorkout(
    val dayIndex: Int, // 0 = Monday .. 6 = Sunday
    val shortDay: String,
    val fullDay: String,
    val muscleGroup: String,
    val focusTagline: String,
    val durationMinutes: Int,
    val intensity: String,
    val estimatedCalories: Int,
    val zone: WorkoutZone,
    val warmupNote: String,
    val exercises: List<ExerciseItem>,
)

data class MembershipPlan(
    val id: String,
    val title: String,
    val priceRupees: Int,
    val billingCycle: String,
    val badge: String,
    val isHighlighted: Boolean,
    val summary: String,
    val features: List<String>,
)

data class ProTip(
    val id: String,
    val title: String,
    val detail: String,
    val accent: String,
)

data class ChallengePhase(
    val weeks: String,
    val title: String,
    val focus: String,
)

enum class HeightUnit { CM, FT_IN }

enum class FitnessGoal(val label: String, val calorieDelta: Int, val proteinPerKg: Float, val summary: String) {
    FAT_LOSS("Fat Loss", -400, 1.9f, "Lean deficit with high protein to preserve strength."),
    MAINTAIN("Recomp", 0, 1.7f, "Maintenance fuel for steady energy and toning."),
    MUSCLE_GAIN("Muscle Gain", 300, 2.0f, "Clean surplus supporting progressive overload."),
}

enum class BiologicalSex(val label: String, val bmrOffset: Int) {
    MALE("Male", 5),
    FEMALE("Female", -161),
}

enum class ActivityLevel(val label: String, val multiplier: Float) {
    MODERATE("3–4 days/wk", 1.55f),
    ACTIVE("6 days/wk", 1.725f),
}

data class GymStatus(
    val isOpen: Boolean,
    val statusText: String,
    val detailText: String,
    val activeSlot: String,
)
