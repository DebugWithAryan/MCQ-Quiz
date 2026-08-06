package com.mcqquiz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcqquiz.app.presentation.navigation.McqNavGraph
import com.mcqquiz.app.presentation.settings.SettingsViewModel
import com.mcqquiz.app.presentation.theme.AppBackground
import com.mcqquiz.app.presentation.theme.McqQuizTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            McqQuizApp()
        }
    }
}

@Composable
fun McqQuizApp(
    settingsViewModel: SettingsViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

    McqQuizTheme(appTheme = settings.theme) {
        AppBackground(appTheme = settings.theme) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
            ) {
                McqNavGraph()
            }
        }
    }
}
