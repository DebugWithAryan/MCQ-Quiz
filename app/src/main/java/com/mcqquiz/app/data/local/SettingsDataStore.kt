package com.mcqquiz.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mcqquiz.app.domain.model.AppSettings
import com.mcqquiz.app.domain.model.AppTheme
import com.mcqquiz.app.domain.model.TimerDuration
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mcq_quiz_settings",
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore = context.settingsDataStore

    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            theme = AppTheme.entries.find { it.name == prefs[KEY_THEME] } ?: AppTheme.PURPLE,
            questionTimerEnabled = prefs[KEY_QUESTION_TIMER_ENABLED] ?: true,
            timerDuration = TimerDuration.entries.find {
                it.seconds == prefs[KEY_TIMER_DURATION]
            } ?: TimerDuration.SEC_30,
            showTotalTimer = prefs[KEY_SHOW_TOTAL_TIMER] ?: true,
        )
    }

    suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { it[KEY_THEME] = theme.name }
    }

    suspend fun setQuestionTimerEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_QUESTION_TIMER_ENABLED] = enabled }
    }

    suspend fun setTimerDuration(duration: TimerDuration) {
        dataStore.edit { it[KEY_TIMER_DURATION] = duration.seconds }
    }

    suspend fun setShowTotalTimer(show: Boolean) {
        dataStore.edit { it[KEY_SHOW_TOTAL_TIMER] = show }
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme")
        private val KEY_QUESTION_TIMER_ENABLED = booleanPreferencesKey("question_timer_enabled")
        private val KEY_TIMER_DURATION = intPreferencesKey("timer_duration")
        private val KEY_SHOW_TOTAL_TIMER = booleanPreferencesKey("show_total_timer")
    }
}
