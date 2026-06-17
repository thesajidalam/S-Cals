package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class CalculationHistory(
    val id: Int,
    val expression: String,
    val result: String,
    val timestamp: Long
)

data class SCalSettings(
    val layout: String = "Standard Grid",      // Standard Grid, Sci-Fi HUD, Radial Wheel, Gesture Split
    val font: String = "Futuristic",            // Space Grotesk, JetBrains Mono, Cyberpunk, Futuristic, Tech HUD, Rounded
    val theme: String = "Cyber Neon",           // Cyber Neon, Liquid Glass, Tesla Minimal, Iron Man HUD, Cosmic Slate
    val animationSpeed: String = "Fluid Spring",// Fast Synth, Fluid Spring, Cinematic, Instant
    val buttonStyle: String = "Neon Glow",      // Neon Glow, Isometric 3D, Cyber Neon Outline, Liquid Pill
    val background: String = "Kinetic Wave",    // Kinetic Wave, Aurora Flow, Cosmic Dust, Obsidian Carbon
    val haptic: String = "Cyber Impulse",       // Light, Medium, Heavy, Cyber Impulse, None
    val soundProfile: String = "Cyber Click",   // Cyber Click, Mechanic Tap, Fluid Synth Pop, None
)

class SCalRepository(private val db: SCalDatabase) {

    private val calculationDao = db.calculationDao()
    private val settingDao = db.settingDao()

    // 1. Calculations History (Decrypted for UI presentation)
    val history: Flow<List<CalculationHistory>> = calculationDao.getAllCalculations().map { entities ->
        entities.map { entity ->
            CalculationHistory(
                id = entity.id,
                expression = entity.expression, // auto-decrypted
                result = entity.result,         // auto-decrypted
                timestamp = entity.timestamp
            )
        }
    }

    suspend fun addCalculation(expression: String, result: String) {
        val encryptedExpr = CryptoHelper.encrypt(expression)
        val encryptedRes = CryptoHelper.encrypt(result)
        val entity = CalculationEntity(
            encryptedExpression = encryptedExpr,
            encryptedResult = encryptedRes
        )
        calculationDao.insertCalculation(entity)
    }

    suspend fun deleteCalculation(id: Int) {
        calculationDao.deleteCalculationById(id)
    }

    suspend fun clearAllHistory() {
        calculationDao.clearHistory()
    }

    // 2. Settings (Key-Value custom encrypted parameters)
    suspend fun saveSetting(key: String, value: String) {
        val encryptedVal = CryptoHelper.encrypt(value)
        settingDao.insertSetting(SettingEntity(key, encryptedVal))
    }

    suspend fun getSetting(key: String, defaultValue: String): String {
        val entity = settingDao.getSettingByKey(key)
        return entity?.value ?: defaultValue
    }

    suspend fun loadSettings(): SCalSettings {
        return SCalSettings(
            layout = getSetting("layout", "Standard Grid"),
            font = getSetting("font", "Futuristic"),
            theme = getSetting("theme", "Cyber Neon"),
            animationSpeed = getSetting("animationSpeed", "Fluid Spring"),
            buttonStyle = getSetting("buttonStyle", "Neon Glow"),
            background = getSetting("background", "Kinetic Wave"),
            haptic = getSetting("haptic", "Cyber Impulse"),
            soundProfile = getSetting("soundProfile", "Cyber Click")
        )
    }
}
