package com.mcqquiz.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcqquiz.app.domain.model.AppSettings
import com.mcqquiz.app.domain.model.AppTheme
import com.mcqquiz.app.domain.model.TimerDuration
import com.mcqquiz.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings(),
        )

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setQuestionTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setQuestionTimerEnabled(enabled) }
    }

    fun setTimerDuration(duration: TimerDuration) {
        viewModelScope.launch { settingsRepository.setTimerDuration(duration) }
    }

    fun setShowTotalTimer(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTotalTimer(show) }
    }
}
