package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.pandeyDataStore: DataStore<Preferences> by preferencesDataStore(name = "pandey_gym_prefs")

data class StoredBodyProfile(
    val heightCm: Float = 172f,
    val weightKg: Float = 70f,
    val age: Int = 24,
    val sex: BiologicalSex = BiologicalSex.MALE,
    val goal: FitnessGoal = FitnessGoal.MUSCLE_GAIN,
    val activityLevel: ActivityLevel = ActivityLevel.ACTIVE,
    val heightUnit: HeightUnit = HeightUnit.CM,
    val waterGlassesToday: Int = 4,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val HEIGHT_CM = floatPreferencesKey("height_cm")
        val WEIGHT_KG = floatPreferencesKey("weight_kg")
        val AGE = intPreferencesKey("age")
        val SEX = stringPreferencesKey("sex")
        val GOAL = stringPreferencesKey("goal")
        val ACTIVITY = stringPreferencesKey("activity")
        val HEIGHT_UNIT = stringPreferencesKey("height_unit")
        val WATER_COUNT = intPreferencesKey("water_count")
        val WATER_DATE = stringPreferencesKey("water_date")
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val profileFlow: Flow<StoredBodyProfile> = context.pandeyDataStore.data.map { prefs ->
        val savedDate = prefs[Keys.WATER_DATE]
        val water = if (savedDate == todayKey()) prefs[Keys.WATER_COUNT] ?: 0 else 0
        StoredBodyProfile(
            heightCm = prefs[Keys.HEIGHT_CM] ?: 172f,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 70f,
            age = prefs[Keys.AGE] ?: 24,
            sex = runCatching { BiologicalSex.valueOf(prefs[Keys.SEX] ?: "MALE") }.getOrDefault(BiologicalSex.MALE),
            goal = runCatching { FitnessGoal.valueOf(prefs[Keys.GOAL] ?: "MUSCLE_GAIN") }.getOrDefault(FitnessGoal.MUSCLE_GAIN),
            activityLevel = runCatching { ActivityLevel.valueOf(prefs[Keys.ACTIVITY] ?: "ACTIVE") }.getOrDefault(ActivityLevel.ACTIVE),
            heightUnit = runCatching { HeightUnit.valueOf(prefs[Keys.HEIGHT_UNIT] ?: "CM") }.getOrDefault(HeightUnit.CM),
            waterGlassesToday = water,
        )
    }

    suspend fun saveProfile(profile: StoredBodyProfile) {
        context.pandeyDataStore.edit { prefs ->
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            prefs[Keys.WEIGHT_KG] = profile.weightKg
            prefs[Keys.AGE] = profile.age
            prefs[Keys.SEX] = profile.sex.name
            prefs[Keys.GOAL] = profile.goal.name
            prefs[Keys.ACTIVITY] = profile.activityLevel.name
            prefs[Keys.HEIGHT_UNIT] = profile.heightUnit.name
        }
    }

    suspend fun saveWaterGlasses(count: Int) {
        context.pandeyDataStore.edit { prefs ->
            prefs[Keys.WATER_COUNT] = count.coerceIn(0, 16)
            prefs[Keys.WATER_DATE] = todayKey()
        }
    }
}
