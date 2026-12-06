package com.amurcanov.tgwsproxy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ProxyConnectionMetricsCard(
    ui: ProxyUiMetrics,
    showMetrics: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!showMetrics) {
        return
    }
    val context = LocalContext.current
    val running = ui.serviceStatus == ProxyServiceStatus.RUNNING ||
        ui.serviceStatus == ProxyServiceStatus.RECONNECTING
    val connectionStatus = if (running) {
        stringResource(R.string.metrics_connected)
    } else {
        stringResource(R.string.metrics_disconnected)
    }
    val routeLabel = if (running) {
        ui.runtime.routeRuntime.activeRouteLabel(context, running)
    } else {
        stringResource(R.string.metrics_route_unavailable)
    }
    val hasTraffic = ui.downloadBps > 0.0 || ui.uploadBps > 0.0
    val speed = if (hasTraffic) {
        ConnectionMetricsFormatter.formatSpeedPair(
            ui.downloadBps,
            ui.uploadBps,
            stringResource(R.string.metrics_idle),
        )
    } else {
        stringResource(R.string.metrics_no_traffic)
    }
    val connections = ui.runtime.activeConnections.toString()

    Card(
        shape = Apple.shapeLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                stringResource(R.string.metrics_state_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
            MetricLine(stringResource(R.string.metrics_connection), connectionStatus)
            AppleDivider()
            MetricLine(stringResource(R.string.metrics_speed), speed)
            AppleDivider()
            MetricLine(stringResource(R.string.metrics_route), routeLabel)
            AppleDivider()
            MetricLine(stringResource(R.string.metrics_connections), connections)
        }
    }
}

@Composable
internal fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(start = 16.dp),
        )
    }
}
