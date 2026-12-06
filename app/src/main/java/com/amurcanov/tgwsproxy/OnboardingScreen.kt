package com.amurcanov.tgwsproxy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun OnboardingDialog(
    onComplete: (dontShowAgain: Boolean) -> Unit,
    onDismiss: (dontShowAgain: Boolean) -> Unit,
) {
    val pages = listOf(
        stringResource(R.string.onboarding_page1),
        stringResource(R.string.onboarding_page2),
        stringResource(R.string.onboarding_page3),
        stringResource(R.string.onboarding_page4),
        stringResource(R.string.onboarding_page5),
    )
    var page by remember { mutableIntStateOf(0) }
    var dontShowAgain by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = { onDismiss(dontShowAgain) }) {
        Surface(
            shape = Apple.shapeDialog,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 22.dp, vertical = 22.dp)
                    .heightIn(max = 520.dp),
            ) {
                Text(
                    stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    stringResource(R.string.onboarding_step, page + 1, pages.size),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pages.indices.forEach { index ->
                        val active = index == page
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 18.dp else 6.dp,
                            animationSpec = tween(240),
                            label = "onboardingDotWidth",
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                Apple.colors.separator
                            },
                            animationSpec = tween(240),
                            label = "onboardingDotColor",
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                }
                AnimatedContent(
                    targetState = page,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                    modifier = Modifier.weight(1f, fill = false),
                    label = "onboardingPage",
                ) { pageIndex ->
                    Text(
                        pages[pageIndex],
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(onClick = { dontShowAgain = !dontShowAgain }) {
                        Text(
                            if (dontShowAgain) {
                                stringResource(R.string.onboarding_dont_show_checked)
                            } else {
                                stringResource(R.string.onboarding_dont_show)
                            },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (page > 0) {
                        TextButton(onClick = { page -= 1 }) {
                            Text(stringResource(R.string.onboarding_back))
                        }
                    }
                    TextButton(onClick = { onDismiss(dontShowAgain) }) {
                        Text(stringResource(R.string.onboarding_skip))
                    }
                    TextButton(
                        onClick = {
                            if (page < pages.lastIndex) {
                                page += 1
                            } else {
                                onComplete(dontShowAgain)
                            }
                        },
                    ) {
                        Text(
                            if (page < pages.lastIndex) {
                                stringResource(R.string.onboarding_next)
                            } else {
                                stringResource(R.string.onboarding_done)
                            },
                        )
                    }
                }
            }
        }
    }
}
