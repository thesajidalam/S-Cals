package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundSynthesizer
import com.example.data.SCalDatabase
import com.example.data.SCalRepository
import com.example.data.SCalSettings
import com.example.haptic.SCalHapticFeedback
import com.example.math.MathEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SCalViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SCalDatabase.getDatabase(application)
    private val repository = SCalRepository(db)

    // Current expression on screen
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    // Current output result
    private val _result = MutableStateFlow("")
    val result: StateFlow<String> = _result.asStateFlow()

    // Selected customization configurations
    private val _settings = MutableStateFlow(SCalSettings())
    val settings: StateFlow<SCalSettings> = _settings.asStateFlow()

    // Calculation history flows
    val historyFlow = repository.history

    // Error states
    private val _hasError = MutableStateFlow(false)
    val hasError: StateFlow<Boolean> = _hasError.asStateFlow()

    init {
        // Load settings asynchronously on startup
        viewModelScope.launch {
            val loadedSettings = repository.loadSettings()
            _settings.value = loadedSettings
        }
    }

    // High level settings modifier
    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            repository.saveSetting(key, value)
            _settings.update { current ->
                when (key) {
                    "layout" -> current.copy(layout = value)
                    "font" -> current.copy(font = value)
                    "theme" -> current.copy(theme = value)
                    "animationSpeed" -> current.copy(animationSpeed = value)
                    "buttonStyle" -> current.copy(buttonStyle = value)
                    "background" -> current.copy(background = value)
                    "haptic" -> current.copy(haptic = value)
                    "soundProfile" -> current.copy(soundProfile = value)
                    else -> current
                }
            }
        }
    }

    // Input actions router
    fun handleInput(input: String) {
        // Core feedback haptics & sounds
        val currentSettings = _settings.value
        SoundSynthesizer.playSound(currentSettings.soundProfile)
        SCalHapticFeedback.performHaptic(getApplication(), currentSettings.haptic)

        when (input) {
            "AC" -> {
                _expression.value = ""
                _result.value = ""
                _hasError.value = false
            }
            "DEL" -> {
                _hasError.value = false
                val current = _expression.value
                if (current.isNotEmpty()) {
                    if (current.endsWith("sin(") || current.endsWith("cos(") || current.endsWith("tan(") || current.endsWith("log(") || current.endsWith("sqrt(")) {
                        // find the last index and truncate the function word
                        _expression.value = current.substringBeforeLast("s").substringBeforeLast("c").substringBeforeLast("t").substringBeforeLast("l")
                    } else if (current.endsWith("ln(")) {
                        _expression.value = current.substring(0, current.length - 3)
                    } else {
                        _expression.value = current.dropLast(1)
                    }
                }
            }
            "=" -> {
                val currentExpr = _expression.value
                if (currentExpr.trim().isEmpty()) return
                val computed = MathEvaluator.evaluate(currentExpr)
                if (computed == "Error" || computed == "Undefined") {
                    _hasError.value = true
                    _result.value = computed
                } else {
                    _hasError.value = false
                    _result.value = computed
                    // Save to Room SQLite securely (will auto-encrypt)
                    viewModelScope.launch {
                        repository.addCalculation(currentExpr, computed)
                    }
                }
            }
            "sin", "cos", "tan", "log", "ln", "sqrt" -> {
                _expression.value += "$input("
            }
            else -> {
                // To prevent starting expression with invalid operations
                val current = _expression.value
                _expression.value = current + input
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
        }
    }
}
