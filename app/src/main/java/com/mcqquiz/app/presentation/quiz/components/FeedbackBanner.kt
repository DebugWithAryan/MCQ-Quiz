package com.mcqquiz.app.presentation.quiz.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mcqquiz.app.presentation.theme.CorrectAnswer
import com.mcqquiz.app.presentation.theme.WrongAnswer

@Composable
fun FeedbackBanner(
    text: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics { contentDescription = text },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
fun CorrectFeedbackBanner(text: String, modifier: Modifier = Modifier) {
    FeedbackBanner(
        text = text,
        color = CorrectAnswer,
        icon = Icons.Default.CheckCircle,
        modifier = modifier,
    )
}

@Composable
fun WrongFeedbackBanner(text: String, modifier: Modifier = Modifier) {
    FeedbackBanner(
        text = text,
        color = WrongAnswer,
        icon = Icons.Default.Error,
        modifier = modifier,
    )
}

@Composable
fun TimeoutFeedbackBanner(text: String, modifier: Modifier = Modifier) {
    FeedbackBanner(
        text = text,
        color = WrongAnswer,
        icon = Icons.Default.Timer,
        modifier = modifier,
    )
}
