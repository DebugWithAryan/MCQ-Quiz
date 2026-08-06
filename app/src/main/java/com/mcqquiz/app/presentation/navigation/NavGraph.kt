package com.mcqquiz.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mcqquiz.app.presentation.quiz.QuizScreen
import com.mcqquiz.app.presentation.results.ResultsRoute
import com.mcqquiz.app.presentation.settings.SettingsScreen
import com.mcqquiz.app.presentation.splash.SplashScreen

@Composable
fun McqNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
    ) {
        composable(
            route = Routes.SPLASH,
            exitTransition = { exitSlideForward() },
        ) {
            SplashScreen(
                onNavigateToQuiz = {
                    navController.navigate(Routes.QUIZ) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.QUIZ,
            enterTransition = { enterSlideForward() },
            exitTransition = { exitSlideForward() },
            popEnterTransition = { enterSlideBack() },
            popExitTransition = { exitSlideBack() },
        ) {
            QuizScreen(
                onQuizFinished = {
                    navController.navigate(Routes.RESULTS) {
                        popUpTo(Routes.QUIZ) { inclusive = true }
                    }
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
            )
        }

        composable(
            route = Routes.RESULTS,
            enterTransition = { enterSlideForward() },
            popExitTransition = { exitSlideBack() },
        ) {
            ResultsRoute(
                onRestart = {
                    navController.navigate(Routes.QUIZ) {
                        popUpTo(Routes.RESULTS) { inclusive = true }
                    }
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
            )
        }

        composable(
            route = Routes.SETTINGS,
            enterTransition = { enterSlideForward() },
            popExitTransition = { exitSlideBack() },
        ) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
