package com.mcqquiz.app.data.repository

import com.mcqquiz.app.data.local.SettingsDataStore
import com.mcqquiz.app.domain.model.AppSettings
import com.mcqquiz.app.domain.model.AppTheme
import com.mcqquiz.app.domain.model.TimerDuration
import com.mcqquiz.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = settingsDataStore.settings

    override suspend fun setTheme(theme: AppTheme) = settingsDataStore.setTheme(theme)

    override suspend fun setQuestionTimerEnabled(enabled: Boolean) =
        settingsDataStore.setQuestionTimerEnabled(enabled)

    override suspend fun setTimerDuration(duration: TimerDuration) =
        settingsDataStore.setTimerDuration(duration)

    override suspend fun setShowTotalTimer(show: Boolean) =
        settingsDataStore.setShowTotalTimer(show)
}
