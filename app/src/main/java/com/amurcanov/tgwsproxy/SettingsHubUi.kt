package com.amurcanov.tgwsproxy

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class SettingsPage {
    HOME,
    CONNECTION,
    ROUTES,
    CLOUDFLARE,
    DIAGNOSTICS_LOGS,
    APP,
}

@Composable
fun SettingsPageHeader(
    @StringRes titleRes: Int,
    @StringRes subtitleRes: Int? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp)) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        subtitleRes?.let { res ->
            Text(
                text = stringResource(res),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
fun SettingsSummaryCard(
    networkLabel: String,
    proxyAddress: String,
    routeLabel: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = Apple.shapeLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = stringResource(R.string.settings_current_config_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
            MetricLine(stringResource(R.string.settings_network_label), networkLabel)
            AppleDivider()
            MetricLine(stringResource(R.string.settings_proxy_label), proxyAddress)
            AppleDivider()
            MetricLine(stringResource(R.string.settings_route_label), routeLabel)
        }
    }
}

@Composable
fun SettingsNavigationCard(
    onConnectionClick: () -> Unit,
    onRoutesClick: () -> Unit,
    onCloudflareClick: () -> Unit,
    onDiagnosticsLogsClick: () -> Unit,
    onUpdatesClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onAppClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = Apple.shapeLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = stringResource(R.string.settings_sections_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
            SettingsNavigationRow(
                title = stringResource(R.string.settings_section_connection_title),
                subtitle = stringResource(R.string.settings_section_connection_subtitle),
                onClick = onConnectionClick,
            )
            AppleDivider()
            SettingsNavigationRow(
                title = stringResource(R.string.settings_section_routes_title),
                subtitle = stringResource(R.string.settings_section_routes_subtitle),
                onClick = onRoutesClick,
            )
            AppleDivider()
            SettingsNavigationRow(
                title = stringResource(R.string.settings_section_cloudflare_title),
                subtitle = stringResource(R.string.settings_section_cloudflare_subtitle),
                onClick = onCloudflareClick,
            )
            AppleDivider()
            SettingsNavigationRow(
                title = stringResource(R.string.settings_section_diagnostics_logs_title),
                subtitle = stringResource(R.string.settings_section_diagnostics_logs_subtitle),
                onClick = onDiagnosticsLogsClick,
            )
            AppleDivider()
            SettingsNavigationRow(
                title = stringResource(R.string.update_title),
                subtitle = stringResource(R.string.update_subtitle),
                onClick = onUpdatesClick,
            )
            AppleDivider()
            SettingsNavigationRow(
                title = stringResource(R.string.feedback_title),
                subtitle = stringResource(R.string.feedback_subtitle),
                onClick = onFeedbackClick,
            )
            AppleDivider()
            SettingsNavigationRow(
                title = stringResource(R.string.settings_section_app_title),
                subtitle = stringResource(R.string.settings_section_app_subtitle),
                onClick = onAppClick,
            )
        }
    }
}

@Composable
fun SettingsNavigationRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        androidx.compose.material3.Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Apple.colors.textTertiary,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
fun SettingsQuickActionsCard(
    onApplyRecommendedRoutes: () -> Unit,
    onCheckRoutes: () -> Unit,
    applyEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = Apple.shapeLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_quick_actions_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onApplyRecommendedRoutes,
                enabled = applyEnabled,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = Apple.shapeMedium,
            ) {
                Text(stringResource(R.string.settings_apply_recommended_routes))
            }
            OutlinedButton(
                onClick = onCheckRoutes,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = Apple.shapeMedium,
            ) {
                Text(stringResource(R.string.settings_check_routes))
            }
        }
    }
}

@Composable
fun SettingsHomeScreen(
    networkLabel: String,
    proxyAddress: String,
    routeLabel: String,
    applyRecommendedEnabled: Boolean,
    onNavigate: (SettingsPage) -> Unit,
    onApplyRecommendedRoutes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(modifier = modifier.fillMaxWidth()) {
        SettingsSummaryCard(
            networkLabel = networkLabel,
            proxyAddress = proxyAddress,
            routeLabel = routeLabel,
        )
        SettingsNavigationCard(
            onConnectionClick = { onNavigate(SettingsPage.CONNECTION) },
            onRoutesClick = { onNavigate(SettingsPage.ROUTES) },
            onCloudflareClick = { onNavigate(SettingsPage.CLOUDFLARE) },
            onDiagnosticsLogsClick = { onNavigate(SettingsPage.DIAGNOSTICS_LOGS) },
            onUpdatesClick = {
                context.startActivity(Intent(context, UpdateActivity::class.java))
            },
            onFeedbackClick = {
                context.startActivity(Intent(context, FeedbackActivity::class.java))
            },
            onAppClick = { onNavigate(SettingsPage.APP) },
        )
        SettingsQuickActionsCard(
            onApplyRecommendedRoutes = onApplyRecommendedRoutes,
            onCheckRoutes = { onNavigate(SettingsPage.DIAGNOSTICS_LOGS) },
            applyEnabled = applyRecommendedEnabled,
        )
    }
}
