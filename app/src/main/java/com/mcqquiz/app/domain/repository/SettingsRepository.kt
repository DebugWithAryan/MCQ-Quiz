package com.mcqquiz.app.domain.repository

import com.mcqquiz.app.domain.model.AppSettings
import com.mcqquiz.app.domain.model.AppTheme
import com.mcqquiz.app.domain.model.TimerDuration
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setTheme(theme: AppTheme)
    suspend fun setQuestionTimerEnabled(enabled: Boolean)
    suspend fun setTimerDuration(duration: TimerDuration)
    suspend fun setShowTotalTimer(show: Boolean)
}
