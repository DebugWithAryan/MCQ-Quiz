package com.mcqquiz.app.presentation.results

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcqquiz.app.presentation.quiz.QuizUiState
import com.mcqquiz.app.presentation.quiz.QuizViewModel

@Composable
fun ResultsRoute(
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is QuizUiState.Finished -> ResultsScreen(
            state = state,
            onRestart = {
                viewModel.restartQuiz()
                onRestart()
            },
            onOpenSettings = onOpenSettings,
        )
        else -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}
