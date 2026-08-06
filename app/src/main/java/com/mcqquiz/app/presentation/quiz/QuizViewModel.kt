package com.mcqquiz.app.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcqquiz.app.domain.model.AppSettings
import com.mcqquiz.app.domain.model.Question
import com.mcqquiz.app.domain.repository.SettingsRepository
import com.mcqquiz.app.domain.usecase.GetQuestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val AUTO_ADVANCE_DELAY_MS = 2000L
private const val TIMER_TICK_MS = 1000L

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var advanceJob: Job? = null
    private var timerJob: Job? = null
    private var cachedQuestions: List<Question>? = null
    private var latestSettings: AppSettings = AppSettings()

    init {
        loadQuestions()
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                latestSettings = settings
                applySettingsToActiveQuiz(settings)
            }
        }
    }

    private fun applySettingsToActiveQuiz(settings: AppSettings) {
        _uiState.update { state ->
            if (state is QuizUiState.InProgress) {
                state.copy(
                    questionTimeLimitSeconds = settings.questionTimeLimitSeconds,
                    showTotalTimer = settings.showTotalTimer,
                    isQuestionTimerActive = settings.isQuestionTimerActive,
                )
            } else {
                state
            }
        }
    }

    fun loadQuestions() {
        advanceJob?.cancel()
        stopTimer()
        viewModelScope.launch {
            _uiState.value = QuizUiState.Loading
            latestSettings = settingsRepository.settings.first()
            getQuestionsUseCase()
                .onSuccess { questions ->
                    if (questions.isEmpty()) {
                        _uiState.value = QuizUiState.Error("No questions available")
                    } else {
                        cachedQuestions = questions
                        startQuiz(questions, latestSettings)
                    }
                }
                .onFailure { error ->
                    _uiState.value = QuizUiState.Error(
                        error.message ?: "Failed to load questions",
                    )
                }
        }
    }

    fun restartQuiz() {
        advanceJob?.cancel()
        stopTimer()
        val questions = cachedQuestions
        if (questions.isNullOrEmpty()) {
            loadQuestions()
            return
        }
        viewModelScope.launch {
            latestSettings = settingsRepository.settings.first()
            startQuiz(questions, latestSettings)
        }
    }

    private fun startQuiz(questions: List<Question>, settings: AppSettings) {
        _uiState.value = QuizUiState.InProgress(
            questions = questions,
            currentIndex = 0,
            questionTimeLimitSeconds = settings.questionTimeLimitSeconds,
            showTotalTimer = settings.showTotalTimer,
            isQuestionTimerActive = settings.isQuestionTimerActive,
        )
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(TIMER_TICK_MS)
                val state = _uiState.value as? QuizUiState.InProgress ?: break

                if (state.isAnswerRevealed) {
                    if (state.showTotalTimer) {
                        _uiState.update {
                            if (it is QuizUiState.InProgress) {
                                it.copy(totalElapsedSeconds = it.totalElapsedSeconds + 1)
                            } else {
                                it
                            }
                        }
                    }
                    continue
                }

                val newQuestionElapsed = if (state.isQuestionTimerActive) {
                    state.questionElapsedSeconds + 1
                } else {
                    state.questionElapsedSeconds
                }
                val timedOut = state.isQuestionTimerActive &&
                    newQuestionElapsed >= state.questionTimeLimitSeconds

                _uiState.update {
                    if (it is QuizUiState.InProgress) {
                        it.copy(
                            totalElapsedSeconds = if (it.showTotalTimer) {
                                it.totalElapsedSeconds + 1
                            } else {
                                it.totalElapsedSeconds
                            },
                            questionElapsedSeconds = newQuestionElapsed,
                            timedOut = timedOut,
                        )
                    } else {
                        it
                    }
                }

                if (timedOut) {
                    handleQuestionTimeout()
                }
            }
        }
    }

    private fun handleQuestionTimeout() {
        val state = _uiState.value as? QuizUiState.InProgress ?: return
        if (state.isAnswerRevealed) return

        _uiState.update {
            state.copy(
                isAnswerRevealed = true,
                timedOut = true,
                currentStreak = 0,
                streakBroken = state.currentStreak > 0,
            )
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(AUTO_ADVANCE_DELAY_MS)
            advanceToNext(wasSkipped = true, timedOut = true)
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectOption(optionIndex: Int) {
        val state = _uiState.value as? QuizUiState.InProgress ?: return
        if (state.isAnswerRevealed) return

        val isCorrect = optionIndex == state.currentQuestion.correctOptionIndex
        val previousStreak = state.currentStreak
        val updatedStreak = if (isCorrect) previousStreak + 1 else 0
        val updatedLongest = maxOf(state.longestStreak, updatedStreak)

        _uiState.update {
            state.copy(
                selectedOptionIndex = optionIndex,
                isAnswerRevealed = true,
                currentStreak = updatedStreak,
                longestStreak = updatedLongest,
                streakBroken = !isCorrect && previousStreak > 0,
                timedOut = false,
            )
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(AUTO_ADVANCE_DELAY_MS)
            advanceToNext(wasSkipped = false, timedOut = false)
        }
    }

    fun skipQuestion() {
        skipQuestion(timedOut = false)
    }

    private fun skipQuestion(timedOut: Boolean) {
        val state = _uiState.value as? QuizUiState.InProgress ?: return
        if (state.isAnswerRevealed) return

        if (state.currentStreak > 0) {
            _uiState.update {
                state.copy(currentStreak = 0, streakBroken = true)
            }
        }

        advanceJob?.cancel()
        advanceToNext(wasSkipped = true, timedOut = timedOut)
    }

    private fun advanceToNext(wasSkipped: Boolean, timedOut: Boolean) {
        val state = _uiState.value as? QuizUiState.InProgress ?: return

        val question = state.currentQuestion
        val selectedIndex = state.selectedOptionIndex
        val isCorrect = !wasSkipped && !timedOut && selectedIndex == question.correctOptionIndex

        val answer = QuestionAnswer(
            questionId = question.id,
            selectedOptionIndex = if (wasSkipped || timedOut) null else selectedIndex,
            isCorrect = isCorrect,
            wasSkipped = wasSkipped || timedOut,
        )

        val updatedAnswers = state.answers + answer
        val updatedCorrect = state.correctCount + if (isCorrect) 1 else 0
        val updatedSkipped = state.skippedCount + if (wasSkipped || timedOut) 1 else 0
        val streakAfterSkip = if (wasSkipped || timedOut) 0 else state.currentStreak
        val nextIndex = state.currentIndex + 1

        if (nextIndex >= state.questions.size) {
            stopTimer()
            _uiState.value = QuizUiState.Finished(
                correctCount = updatedCorrect,
                totalQuestions = state.totalQuestions,
                skippedCount = updatedSkipped,
                longestStreak = state.longestStreak,
                totalElapsedSeconds = state.totalElapsedSeconds,
                answers = updatedAnswers,
            )
        } else {
            _uiState.value = state.copy(
                currentIndex = nextIndex,
                selectedOptionIndex = null,
                isAnswerRevealed = false,
                correctCount = updatedCorrect,
                skippedCount = updatedSkipped,
                currentStreak = streakAfterSkip,
                streakBroken = false,
                answers = updatedAnswers,
                questionElapsedSeconds = 0,
                timedOut = false,
            )
        }
    }
}
