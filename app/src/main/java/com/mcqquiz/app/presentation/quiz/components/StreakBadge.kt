package com.mcqquiz.app.presentation.quiz.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mcqquiz.app.presentation.theme.Dimens
import com.mcqquiz.app.presentation.theme.StreakColors

@Composable
fun StreakBadge(
    currentStreak: Int,
    isActive: Boolean,
    streakBroken: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = StreakColors
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(streakBroken) {
        if (streakBroken) {
            repeat(3) {
                shakeOffset.animateTo(6f, tween(50))
                shakeOffset.animateTo(-6f, tween(50))
            }
            shakeOffset.animateTo(0f, tween(50))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "streakPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "streakScale",
    )

    val backgroundColor by animateColorAsState(
        targetValue = when {
            isActive -> colors.container
            currentStreak > 0 -> colors.container.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(300),
        label = "streakBg",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> colors.border
            currentStreak > 0 -> colors.border.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        },
        animationSpec = tween(300),
        label = "streakBorder",
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            isActive -> colors.onActive
            currentStreak > 0 -> colors.active
            else -> colors.inactive
        },
        animationSpec = tween(300),
        label = "streakContent",
    )

    val label = when {
        isActive -> "On fire, $currentStreak streak"
        currentStreak > 0 -> "$currentStreak streak"
        else -> "No streak"
    }

    Box(
        modifier = modifier
            .offset(x = shakeOffset.value.dp)
            .height(Dimens.streakBadgeHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = if (isActive) pulseScale else 1f
                    scaleY = if (isActive) pulseScale else 1f
                }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = if (currentStreak > 0) "$currentStreak" else "0",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
            )
            if (isActive) {
                Text(
                    text = "ON FIRE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.active,
                )
            }
        }
    }
}
