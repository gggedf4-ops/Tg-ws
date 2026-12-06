package com.amurcanov.tgwsproxy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Визуальное состояние главной кнопки. Выводится из уже существующих данных
 * (isRunning и ProxyServiceStatus) и ничего не меняет в логике запуска.
 */
internal fun resolveHomeStatus(
    isRunning: Boolean,
    reported: ProxyServiceStatus,
): ProxyServiceStatus = when {
    !isRunning -> if (reported == ProxyServiceStatus.ERROR) ProxyServiceStatus.ERROR else ProxyServiceStatus.STOPPED
    reported == ProxyServiceStatus.STOPPED -> ProxyServiceStatus.RUNNING
    else -> reported
}

@Composable
private fun statusLabel(status: ProxyServiceStatus): String = when (status) {
    ProxyServiceStatus.STOPPED -> stringResource(R.string.status_stopped)
    ProxyServiceStatus.STARTING -> stringResource(R.string.notification_status_starting)
    ProxyServiceStatus.RUNNING -> stringResource(R.string.status_running)
    ProxyServiceStatus.RECONNECTING -> stringResource(R.string.notification_status_reconnecting)
    ProxyServiceStatus.ERROR -> stringResource(R.string.status_error)
}

@Composable
private fun statusAccent(status: ProxyServiceStatus): Color {
    val apple = Apple.colors
    return when (status) {
        ProxyServiceStatus.RUNNING -> apple.success
        ProxyServiceStatus.STARTING, ProxyServiceStatus.RECONNECTING -> apple.warning
        ProxyServiceStatus.ERROR -> apple.danger
        ProxyServiceStatus.STOPPED -> apple.textTertiary
    }
}

/** Крупный статус над кнопкой: точка состояния и название. */
@Composable
fun ProxyStatusHeader(
    status: ProxyServiceStatus,
    modifier: Modifier = Modifier,
) {
    val accent by animateColorAsState(statusAccent(status), tween(300), label = "statusAccent")
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AppleStatusDot(color = accent, size = 9.dp)
        Spacer(modifier = Modifier.width(10.dp))
        AnimatedContent(
            targetState = statusLabel(status),
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) },
            label = "statusLabel",
        ) { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * Главная кнопка подключения. Круглая, с тонким кольцом, инвертируется при включении.
 * Поведение клика целиком определяет вызывающий код через [onClick].
 */
@Composable
fun ProxyConnectButton(
    running: Boolean,
    status: ProxyServiceStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val apple = Apple.colors
    val label = if (running) stringResource(R.string.stop_proxy) else stringResource(R.string.start_proxy)
    val busy = status == ProxyServiceStatus.STARTING || status == ProxyServiceStatus.RECONNECTING
    val isError = status == ProxyServiceStatus.ERROR

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "connectPress",
    )

    val disc by animateColorAsState(
        targetValue = if (running && !isError) apple.textPrimary else apple.card,
        animationSpec = tween(320),
        label = "connectDisc",
    )
    val icon by animateColorAsState(
        targetValue = when {
            isError -> apple.danger
            running -> apple.canvas
            else -> apple.textPrimary
        },
        animationSpec = tween(320),
        label = "connectIcon",
    )
    val ring by animateColorAsState(
        targetValue = when {
            isError -> apple.danger
            busy -> apple.warning
            running -> apple.success
            else -> apple.separator
        },
        animationSpec = tween(320),
        label = "connectRing",
    )

    val pulse = rememberInfiniteTransition(label = "connectPulse")
    val glow by pulse.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "connectGlow",
    )
    val glowAlpha = if (running && !busy && !isError) glow else 0f

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(148.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center,
        ) {
            // мягкое свечение вокруг включённой кнопки
            Box(
                modifier = Modifier
                    .size(148.dp)
                    .alpha(glowAlpha)
                    .clip(CircleShape)
                    .background(apple.success),
            )
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(apple.canvas)
                    .border(width = 1.5.dp, color = ring, shape = CircleShape),
            )
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .background(disc)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    )
                    .semantics {
                        role = Role.Button
                        contentDescription = label
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PowerSettingsNew,
                    contentDescription = null,
                    tint = icon,
                    modifier = Modifier.size(40.dp),
                )
            }
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(124.dp),
                    color = apple.warning,
                    strokeWidth = 2.dp,
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        AnimatedContent(
            targetState = label,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
            label = "connectLabel",
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
