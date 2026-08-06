package com.mcqquiz.app.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

private const val NAV_ANIM_DURATION = 350

fun AnimatedContentTransitionScope<*>.enterSlideForward() =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> fullWidth },
        animationSpec = tween(NAV_ANIM_DURATION),
    ) + fadeIn(tween(NAV_ANIM_DURATION))

fun AnimatedContentTransitionScope<*>.exitSlideForward() =
    slideOutHorizontally(
        targetOffsetX = { fullWidth -> -fullWidth },
        animationSpec = tween(NAV_ANIM_DURATION),
    ) + fadeOut(tween(NAV_ANIM_DURATION))

fun AnimatedContentTransitionScope<*>.enterSlideBack() =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> -fullWidth },
        animationSpec = tween(NAV_ANIM_DURATION),
    ) + fadeIn(tween(NAV_ANIM_DURATION))

fun AnimatedContentTransitionScope<*>.exitSlideBack() =
    slideOutHorizontally(
        targetOffsetX = { fullWidth -> fullWidth },
        animationSpec = tween(NAV_ANIM_DURATION),
    ) + fadeOut(tween(NAV_ANIM_DURATION))
