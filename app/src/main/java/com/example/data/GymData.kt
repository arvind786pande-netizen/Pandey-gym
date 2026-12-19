package com.example.data

import java.util.Calendar

object GymData {
    const val GYM_NAME = "PANDEY GYM"
    const val OWNER_NAME = "Arvind Pandey"
    const val PHONE_DISPLAY = "+91 7007734812"
    const val PHONE_RAW = "+917007734812"
    const val WHATSAPP_DIGITS = "917007734812"
    const val EMAIL = "pandeya0760@gmail.com"
    const val ADDRESS = "Nighasan Road, Gausala Market, Balu Deeh, Lakhimpur Kheri, UP 262701"
    const val WEBSITE_URL = "https://gym-pandey.vercel.app/"
    const val MAPS_QUERY = "Pandey+Gym+Nighasan+Road+Gausala+Market+Lakhimpur+Kheri+Uttar+Pradesh+262701"

    fun currentDayIndex(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun currentGymStatus(): GymStatus {
        val cal = Calendar.getInstance()
        val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val morningOpen = 5 * 60
        val morningClose = 10 * 60
        val eveningOpen = 16 * 60
        val eveningClose = 22 * 60

        return when {
            minutes in morningOpen until morningClose -> GymStatus(
                isOpen = true,
                statusText = "OPEN NOW",
                detailText = "Morning session closes at 10:00 AM",
                activeSlot = "Morning Slot",
            )
            minutes in eveningOpen until eveningClose -> GymStatus(
                isOpen = true,
                statusText = "OPEN NOW",
                detailText = "Evening session closes at 10:00 PM",
                activeSlot = "Evening Slot",
            )
            minutes < morningOpen -> GymStatus(
                isOpen = false,
                statusText = "CLOSED",
                detailText = "Opens today at 5:00 AM (Morning)",
                activeSlot = "Next: 5:00 AM",
            )
            minutes in morningClose until eveningOpen -> GymStatus(
                isOpen = false,
                statusText = "MIDDAY BREAK",
                detailText = "Reopens at 4:00 PM (Evening)",
                activeSlot = "Next: 4:00 PM",
            )
            else -> GymStatus(
                isOpen = false,
                statusText = "CLOSED",
                detailText = "Opens tomorrow at 5:00 AM",
                activeSlot = "Next: 5:00 AM",
            )
        }
    }

    val weeklySchedule: List<DayWorkout> = listOf(
        DayWorkout(
            dayIndex = 0,
            shortDay = "MON",
            fullDay = "Monday",
            muscleGroup = "Chest",
            focusTagline = "Pressing power, upper shelf & pec stretch",
            durationMinutes = 60,
            intensity = "High",
            estimatedCalories = 410,
            zone = WorkoutZone.STRENGTH,
            warmupNote = "5 min arm circles, band pull-aparts & 2 light bench ramp-up sets.",
            exercises = listOf(
                ExerciseItem(
                    id = "mon_1",
                    name = "Flat Barbell Bench Press",
                    sets = "4",
                    reps = "8–10",
                    restSeconds = 90,
                    equipment = "Barbell & Flat Bench",
                    formCue = "Retract shoulder blades, lower bar smoothly to mid-chest, drive feet into the floor.",
                ),
                ExerciseItem(
                    id = "mon_2",
                    name = "Incline Dumbbell Press",
                    sets = "4",
                    reps = "10–12",
                    restSeconds = 75,
                    equipment = "Dumbbells & Incline Bench",
                    formCue = "Set bench to 30°. Keep elbows slightly tucked at 45° and squeeze upper chest at top.",
                ),
                ExerciseItem(
                    id = "mon_3",
                    name = "Cable Chest Flyes",
                    sets = "3",
                    reps = "12–15",
                    restSeconds = 60,
                    equipment = "Dual Cable Stack",
                    formCue = "Maintain a soft elbow bend and pause 1 second at peak contraction.",
                ),
                ExerciseItem(
                    id = "mon_4",
                    name = "Seated Machine Chest Press",
                    sets = "3",
                    reps = "12",
                    restSeconds = 60,
                    equipment = "Chest Press Machine",
                    formCue = "Control the negative for 2 full seconds without letting weights slam.",
                ),
                ExerciseItem(
                    id = "mon_5",
                    name = "Decline / Floor Push-Up Finisher",
                    sets = "3",
                    reps = "To Failure",
                    restSeconds = 60,
                    equipment = "Bodyweight",
                    formCue = "Brace core tight so hips stay level from shoulders to heels.",
                ),
            ),
        ),
        DayWorkout(
            dayIndex = 1,
            shortDay = "TUE",
            fullDay = "Tuesday",
            muscleGroup = "Triceps",
            focusTagline = "Long-head stretch, lockout strength & horseshoe detail",
            durationMinutes = 48,
            intensity = "Moderate–High",
            estimatedCalories = 320,
            zone = WorkoutZone.STRENGTH,
            warmupNote = "Warm elbows with 2 sets of light rope pushdowns & wrist rotations.",
            exercises = listOf(
                ExerciseItem(
                    id = "tue_1",
                    name = "Close-Grip Barbell Press",
                    sets = "4",
                    reps = "8–10",
                    restSeconds = 90,
                    equipment = "Barbell & Flat Bench",
                    formCue = "Grip shoulder-width apart, keep elbows tight to torso for pure triceps drive.",
                ),
                ExerciseItem(
                    id = "tue_2",
                    name = "EZ-Bar Skull Crushers",
                    sets = "3",
                    reps = "10–12",
                    restSeconds = 75,
                    equipment = "EZ-Bar & Bench",
                    formCue = "Angle upper arms slightly behind your head to keep constant tension on the long head.",
                ),
                ExerciseItem(
                    id = "tue_3",
                    name = "Rope Cable Pushdowns",
                    sets = "4",
                    reps = "12–15",
                    restSeconds = 60,
                    equipment = "Cable Tower & Rope",
                    formCue = "Flare rope ends outward at the bottom while pinning elbows by your ribs.",
                ),
                ExerciseItem(
                    id = "tue_4",
                    name = "Overhead Dumbbell Extension",
                    sets = "3",
                    reps = "12",
                    restSeconds = 60,
                    equipment = "Single Dumbbell",
                    formCue = "Lower deep behind the neck with control and extend straight overhead.",
                ),
                ExerciseItem(
                    id = "tue_5",
                    name = "Parallel Bar / Bench Dips",
                    sets = "3",
                    reps = "12–15",
                    restSeconds = 60,
                    equipment = "Dip Station",
                    formCue = "Stay upright to bias the triceps; descend until upper arms hit parallel.",
                ),
            ),
        ),
        DayWorkout(
            dayIndex = 2,
            shortDay = "WED",
            fullDay = "Wednesday",
            muscleGroup = "Back",
            focusTagline = "Lat width, mid-back thickness & posterior posture",
            durationMinutes = 65,
            intensity = "High",
            estimatedCalories = 445,
            zone = WorkoutZone.STRENGTH,
            warmupNote = "Dead hangs for 30 sec, cat-cow spine mobility & light lat pulldowns.",
            exercises = listOf(
                ExerciseItem(
                    id = "wed_1",
                    name = "Wide-Grip Lat Pulldown",
                    sets = "4",
                    reps = "10–12",
                    restSeconds = 75,
                    equipment = "Lat Pulldown Machine",
                    formCue = "Initiate by depressing shoulders, pull bar to upper chest—never behind the neck.",
                ),
                ExerciseItem(
                    id = "wed_2",
                    name = "Bent-Over Barbell Row",
                    sets = "4",
                    reps = "8–10",
                    restSeconds = 90,
                    equipment = "Barbell",
                    formCue = "Hinge at hips with a neutral flat spine; pull bar into your lower ribs.",
                ),
                ExerciseItem(
                    id = "wed_3",
                    name = "Seated Cable Row",
                    sets = "3",
                    reps = "12",
                    restSeconds = 75,
                    equipment = "Cable Row Station",
                    formCue = "Keep torso tall, drive elbows past your hips, pause for a hard mid-back squeeze.",
                ),
                ExerciseItem(
                    id = "wed_4",
                    name = "Single-Arm Dumbbell Row",
                    sets = "3",
                    reps = "10 / side",
                    restSeconds = 60,
                    equipment = "Dumbbell & Bench",
                    formCue = "Pull dumbbell back toward your hip pocket rather than straight up to your shoulder.",
                ),
                ExerciseItem(
                    id = "wed_5",
                    name = "Straight-Arm Rope Pulldown",
                    sets = "3",
                    reps = "15",
                    restSeconds = 60,
                    equipment = "High Cable Pulley",
                    formCue = "Sweep hands down to your thighs focusing on pure lat stretch and contraction.",
                ),
            ),
        ),
        DayWorkout(
            dayIndex = 3,
            shortDay = "THU",
            fullDay = "Thursday",
            muscleGroup = "Biceps",
            focusTagline = "Peak curl tension, brachialis width & forearm grip",
            durationMinutes = 45,
            intensity = "Moderate",
            estimatedCalories = 300,
            zone = WorkoutZone.STRENGTH,
            warmupNote = "Light empty-bar curls and forearm flex/extend stretches for 3 minutes.",
            exercises = listOf(
                ExerciseItem(
                    id = "thu_1",
                    name = "Standing Barbell Curl",
                    sets = "4",
                    reps = "8–10",
                    restSeconds = 75,
                    equipment = "Straight Bar / EZ-Bar",
                    formCue = "Zero torso swing—lock elbows at your sides and lower for 2 full seconds.",
                ),
                ExerciseItem(
                    id = "thu_2",
                    name = "Incline Dumbbell Curl",
                    sets = "3",
                    reps = "12",
                    restSeconds = 60,
                    equipment = "Dumbbells & 45° Bench",
                    formCue = "Let arms hang fully behind the torso for a deep stretch at the bottom.",
                ),
                ExerciseItem(
                    id = "thu_3",
                    name = "Cross-Body Hammer Curl",
                    sets = "3",
                    reps = "12",
                    restSeconds = 60,
                    equipment = "Dumbbells",
                    formCue = "Neutral thumbs-up grip builds thick arms and stronger forearms.",
                ),
                ExerciseItem(
                    id = "thu_4",
                    name = "Preacher Curl Machine",
                    sets = "3",
                    reps = "12–15",
                    restSeconds = 60,
                    equipment = "Preacher Bench / Machine",
                    formCue = "Keep armpits snug on the pad and avoid hyperextending at the bottom.",
                ),
                ExerciseItem(
                    id = "thu_5",
                    name = "Reverse Cable Curl",
                    sets = "3",
                    reps = "15",
                    restSeconds = 45,
                    equipment = "Cable Tower",
                    formCue = "Overhand grip targets brachioradialis for balanced forearm development.",
                ),
            ),
        ),
        DayWorkout(
            dayIndex = 4,
            shortDay = "FRI",
            fullDay = "Friday",
            muscleGroup = "Shoulders",
            focusTagline = "3D deltoid caps, overhead press & rear-delt balance",
            durationMinutes = 55,
            intensity = "High",
            estimatedCalories = 385,
            zone = WorkoutZone.STRENGTH,
            warmupNote = "Rotator cuff external rotations, wall slides & light side raises.",
            exercises = listOf(
                ExerciseItem(
                    id = "fri_1",
                    name = "Seated Dumbbell Shoulder Press",
                    sets = "4",
                    reps = "8–10",
                    restSeconds = 90,
                    equipment = "Dumbbells & Upright Bench",
                    formCue = "Keep wrists stacked over elbows and avoid arching your lower back.",
                ),
                ExerciseItem(
                    id = "fri_2",
                    name = "Dumbbell Lateral Raise",
                    sets = "4",
                    reps = "15",
                    restSeconds = 60,
                    equipment = "Light–Medium Dumbbells",
                    formCue = "Lead slightly with elbows in the scapular plane—stop cleanly at shoulder height.",
                ),
                ExerciseItem(
                    id = "fri_3",
                    name = "Cable Face Pulls",
                    sets = "3",
                    reps = "15",
                    restSeconds = 60,
                    equipment = "High Cable & Rope",
                    formCue = "Pull rope toward your forehead while rotating thumbs backward.",
                ),
                ExerciseItem(
                    id = "fri_4",
                    name = "Rear Delt Reverse Pec Deck",
                    sets = "3",
                    reps = "12–15",
                    restSeconds = 60,
                    equipment = "Pec Deck Machine",
                    formCue = "Sweep arms wide without shrugging traps to isolate posterior delts.",
                ),
                ExerciseItem(
                    id = "fri_5",
                    name = "Barbell / Dumbbell Shrugs",
                    sets = "3",
                    reps = "12",
                    restSeconds = 60,
                    equipment = "Dumbbells / Barbell",
                    formCue = "Lift traps straight up toward your ears, hold 1 full second, lower slowly.",
                ),
            ),
        ),
        DayWorkout(
            dayIndex = 5,
            shortDay = "SAT",
            fullDay = "Saturday",
            muscleGroup = "Legs",
            focusTagline = "Quad power, hamstring drive & bulletproof calves",
            durationMinutes = 68,
            intensity = "Peak",
            estimatedCalories = 510,
            zone = WorkoutZone.STRENGTH,
            warmupNote = "5 min brisk treadmill walk, hip openers, bodyweight squats & ankle mobility.",
            exercises = listOf(
                ExerciseItem(
                    id = "sat_1",
                    name = "Barbell Back Squat",
                    sets = "4",
                    reps = "8–10",
                    restSeconds = 120,
                    equipment = "Squat Rack & Barbell",
                    formCue = "Brace core, push knees out in line with toes, squat to at least parallel.",
                ),
                ExerciseItem(
                    id = "sat_2",
                    name = "Leg Press",
                    sets = "4",
                    reps = "10–12",
                    restSeconds = 90,
                    equipment = "45° Leg Press",
                    formCue = "Lower sled until hips stay pinned to seat; never lock knees violently at the top.",
                ),
                ExerciseItem(
                    id = "sat_3",
                    name = "Romanian Deadlift (RDL)",
                    sets = "3",
                    reps = "10–12",
                    restSeconds = 90,
                    equipment = "Barbell / Dumbbells",
                    formCue = "Keep bar close to thighs and hinge hips back until deep hamstring tension.",
                ),
                ExerciseItem(
                    id = "sat_4",
                    name = "Leg Extension & Hamstring Curl",
                    sets = "3",
                    reps = "15",
                    restSeconds = 60,
                    equipment = "Leg Machines",
                    formCue = "Superset quad extension with seated/lying curl for a complete leg pump.",
                ),
                ExerciseItem(
                    id = "sat_5",
                    name = "Standing Calf Raises",
                    sets = "4",
                    reps = "15–20",
                    restSeconds = 45,
                    equipment = "Calf Raise Machine",
                    formCue = "Full stretch at the bottom for 2 seconds, drive high onto big toes.",
                ),
            ),
        ),
        DayWorkout(
            dayIndex = 6,
            shortDay = "SUN",
            fullDay = "Sunday",
            muscleGroup = "Cardio & Recovery",
            focusTagline = "Heart conditioning, core stability & active muscle repair",
            durationMinutes = 40,
            intensity = "Moderate",
            estimatedCalories = 340,
            zone = WorkoutZone.CARDIO,
            warmupNote = "Optional full rest if fatigued—otherwise keep heart rate comfortable and conversational.",
            exercises = listOf(
                ExerciseItem(
                    id = "sun_1",
                    name = "Incline Treadmill Power Walk",
                    sets = "1",
                    reps = "15 min",
                    restSeconds = 60,
                    equipment = "Treadmill (8–12% incline)",
                    formCue = "Walk briskly at 4.5–5.5 km/h without holding the handrails for steady fat burn.",
                ),
                ExerciseItem(
                    id = "sun_2",
                    name = "Treadmill Interval Finisher",
                    sets = "5",
                    reps = "1 min fast / 1 min walk",
                    restSeconds = 60,
                    equipment = "Treadmill",
                    formCue = "Keep landing light and rhythmic; reset breathing during every walking interval.",
                ),
                ExerciseItem(
                    id = "sun_3",
                    name = "Hanging Knee Raises",
                    sets = "3",
                    reps = "15",
                    restSeconds = 45,
                    equipment = "Pull-Up Bar",
                    formCue = "Curl your pelvis up slightly at the top to engage lower abs instead of swinging.",
                ),
                ExerciseItem(
                    id = "sun_4",
                    name = "Forearm Plank Hold",
                    sets = "3",
                    reps = "45–60 sec",
                    restSeconds = 45,
                    equipment = "Floor Mat",
                    formCue = "Squeeze glutes, press elbows into mat, and breathe steadily through your nose.",
                ),
                ExerciseItem(
                    id = "sun_5",
                    name = "Full-Body Mobility & Stretch",
                    sets = "1",
                    reps = "10 min",
                    restSeconds = 30,
                    equipment = "Floor Mat",
                    formCue = "Target hip flexors, hamstrings, lats, and chest to recover faster for Monday.",
                ),
            ),
        ),
    )

    val membershipPlans: List<MembershipPlan> = listOf(
        MembershipPlan(
            id = "general",
            title = "General Membership",
            priceRupees = 700,
            billingCycle = "/ month",
            badge = "MOST POPULAR",
            isHighlighted = false,
            summary = "Complete access to free weights, strength machines, and daily training slots.",
            features = listOf(
                "Full access to all strength & gym equipment",
                "Morning (5–10 AM) & Evening (4–10 PM) slots",
                "Open all 7 days (Monday – Sunday)",
                "Clean, hygienic & well-maintained floor",
                "7-day guided split routine access",
            ),
        ),
        MembershipPlan(
            id = "treadmill",
            title = "Treadmill Membership",
            priceRupees = 1000,
            billingCycle = "/ month",
            badge = "BEST VALUE • CARDIO+",
            isHighlighted = true,
            summary = "Everything in General plus dedicated commercial treadmill access & priority slots.",
            features = listOf(
                "All General Membership benefits included",
                "Dedicated commercial treadmill access",
                "Priority treadmill scheduling during peak hours",
                "Ideal for weight loss & heart conditioning",
                "Clean, hygienic & well-maintained floor",
            ),
        ),
    )

    val proTips: List<ProTip> = listOf(
        ProTip(
            id = "tip_rest",
            title = "Rest Is Crucial",
            detail = "Take at least one full recovery day per week so torn muscle fibers rebuild stronger.",
            accent = "Recovery",
        ),
        ProTip(
            id = "tip_consistency",
            title = "Stay Consistent 8–12 Weeks",
            detail = "Real transformation compounds over 2–3 months of showing up and adding small reps or weight.",
            accent = "Discipline",
        ),
        ProTip(
            id = "tip_nutrition",
            title = "Fuel With Balanced Nutrition",
            detail = "Pair every workout with adequate protein (paneer, eggs, dal, chicken, whey), veggies & 3L water.",
            accent = "Nutrition",
        ),
        ProTip(
            id = "tip_track",
            title = "Track Your Progress",
            detail = "Check off every exercise, honor rest intervals, and review your BMI & bodyweight trend monthly.",
            accent = "Progress",
        ),
    )

    val challengePhases: List<ChallengePhase> = listOf(
        ChallengePhase("WK 1–3", "Foundation & Form", "Lock in posture, breathing, and steady attendance 6 days/week."),
        ChallengePhase("WK 4–8", "Progressive Overload", "Gradually increase working weights and refine daily protein targets."),
        ChallengePhase("WK 9–12", "Peak Transformation", "Sharpen conditioning, tighten rest periods, and hit personal bests."),
    )
}
