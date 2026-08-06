package com.mcqquiz.app.domain.model

enum class AppTheme(val label: String) {
    PURPLE("Purple"),
    OCEAN("Ocean"),
    SUNSET("Sunset"),
    FOREST("Forest"),
}

enum class TimerDuration(val seconds: Int, val label: String) {
    SEC_15(15, "15 sec"),
    SEC_30(30, "30 sec"),
    SEC_45(45, "45 sec"),
    SEC_60(60, "60 sec"),
}

data class AppSettings(
    val theme: AppTheme = AppTheme.PURPLE,
    val questionTimerEnabled: Boolean = true,
    val timerDuration: TimerDuration = TimerDuration.SEC_30,
    val showTotalTimer: Boolean = true,
) {
    val questionTimeLimitSeconds: Int
        get() = if (questionTimerEnabled) timerDuration.seconds else Int.MAX_VALUE

    val isQuestionTimerActive: Boolean get() = questionTimerEnabled
}
