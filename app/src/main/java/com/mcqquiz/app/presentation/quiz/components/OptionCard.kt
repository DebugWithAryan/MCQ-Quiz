package com.mcqquiz.app.presentation.quiz.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mcqquiz.app.presentation.theme.CorrectAnswer
import com.mcqquiz.app.presentation.theme.Dimens
import com.mcqquiz.app.presentation.theme.WrongAnswer

@Composable
fun OptionCard(
    label: String,
    text: String,
    revealState: OptionRevealState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    animationDelayIndex: Int = 0,
    entranceProgress: Float = 1f,
) {
    val targetBorderColor = when (revealState) {
        OptionRevealState.Correct -> CorrectAnswer
        OptionRevealState.Wrong -> WrongAnswer
        OptionRevealState.Default -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        OptionRevealState.Dimmed -> MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
    }

    val targetContainerColor = when (revealState) {
        OptionRevealState.Correct -> CorrectAnswer.copy(alpha = 0.12f)
        OptionRevealState.Wrong -> WrongAnswer.copy(alpha = 0.12f)
        OptionRevealState.Default -> MaterialTheme.colorScheme.surface
        OptionRevealState.Dimmed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    val borderColor by animateColorAsState(targetBorderColor, tween(350), label = "optionBorder")
    val containerColor by animateColorAsState(targetContainerColor, tween(350), label = "optionBg")

    val revealScale by animateFloatAsState(
        targetValue = if (revealState == OptionRevealState.Correct || revealState == OptionRevealState.Wrong) 1.02f else 1f,
        animationSpec = tween(250),
        label = "optionRevealScale",
    )

    val textColor = when (revealState) {
        OptionRevealState.Dimmed -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val labelBg = when (revealState) {
        OptionRevealState.Correct -> CorrectAnswer.copy(alpha = 0.18f)
        OptionRevealState.Wrong -> WrongAnswer.copy(alpha = 0.18f)
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    val labelColor = when (revealState) {
        OptionRevealState.Correct -> CorrectAnswer
        OptionRevealState.Wrong -> WrongAnswer
        else -> MaterialTheme.colorScheme.primary
    }

    val semanticsLabel = when (revealState) {
        OptionRevealState.Correct -> "Option $label, correct answer: $text"
        OptionRevealState.Wrong -> "Option $label, your answer, incorrect: $text"
        else -> "Option $label: $text"
    }

    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .scale(revealScale * entranceProgress)
            .semantics { contentDescription = semanticsLabel },
        shape = RoundedCornerShape(Dimens.optionRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (revealState == OptionRevealState.Default) 2.dp else 6.dp,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.cardPadding, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.badgeSize)
                    .background(labelBg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = labelColor,
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
            )
            when (revealState) {
                OptionRevealState.Correct -> Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = CorrectAnswer,
                    modifier = Modifier.size(Dimens.iconSize),
                )
                OptionRevealState.Wrong -> Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = WrongAnswer,
                    modifier = Modifier.size(Dimens.iconSize),
                )
                else -> Unit
            }
        }
    }
}
