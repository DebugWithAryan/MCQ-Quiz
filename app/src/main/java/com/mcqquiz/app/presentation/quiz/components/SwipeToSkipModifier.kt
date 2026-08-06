package com.mcqquiz.app.presentation.quiz.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

private const val SWIPE_THRESHOLD_PX = 120f

fun Modifier.swipeRightToSkip(
    enabled: Boolean,
    onSwipe: () -> Unit,
): Modifier = pointerInput(enabled) {
    if (!enabled) return@pointerInput

    var totalDrag = 0f
    detectHorizontalDragGestures(
        onDragStart = { totalDrag = 0f },
        onHorizontalDrag = { _, dragAmount ->
            if (dragAmount > 0f) totalDrag += dragAmount
        },
        onDragEnd = {
            if (totalDrag >= SWIPE_THRESHOLD_PX) onSwipe()
            totalDrag = 0f
        },
        onDragCancel = { totalDrag = 0f },
    )
}
