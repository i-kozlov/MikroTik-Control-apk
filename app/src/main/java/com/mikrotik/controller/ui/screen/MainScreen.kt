package com.mikrotik.controller.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mikrotik.controller.R
import com.mikrotik.controller.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState = viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.value.error) {
        uiState.value.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_mikrotik_controller)) },
                actions = {
                    IconButton(onClick = { viewModel.refreshStates() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.button_refresh))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.value.isLoading) {
                    CircularProgressIndicator()
                } else {
                    StatusSection(
                        tvEnabled = uiState.value.tvEnabled,
                        blockEverythingEnabled = uiState.value.blockEverythingEnabled,
                        onEnableTv = { viewModel.enableTv() },
                        onDisableTv = { viewModel.disableTv() },
                        onBlockEverything = { viewModel.blockEverything() },
                        onDisableBlockEverything = { duration ->
                            viewModel.disableBlockEverything(duration)
                        }
                    )
                }
            }
            ConnectionStatusFooter(
                status = uiState.value.connectionStatus,
                isConnected = uiState.value.isConnected
            )
        }
    }
}

@Composable
private fun StatusSection(
    tvEnabled: Boolean,
    blockEverythingEnabled: Boolean,
    onEnableTv: () -> Unit,
    onDisableTv: () -> Unit,
    onBlockEverything: () -> Unit,
    onDisableBlockEverything: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.label_allow_tv),
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = tvEnabled,
                onCheckedChange = { if (it) onEnableTv() else onDisableTv() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        StatusCard(
            title = stringResource(R.string.label_blocking),
            isEnabled = blockEverythingEnabled,
            enableText = if (blockEverythingEnabled) stringResource(R.string.label_enabled) else stringResource(R.string.label_disabled)
        )

        if (blockEverythingEnabled) {
            Text(
                stringResource(R.string.label_disable_for),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp)
            )

            val durations = listOf(
                stringResource(R.string.duration_15_min) to "on_for_min_15" to Color(0xFF4CAF50),    // Green
                stringResource(R.string.duration_30_min) to "on_for_min_30" to Color(0xFF8BC34A),   // Light Green
                stringResource(R.string.duration_60_min) to "on_for_min_60" to Color(0xFFFFD700),   // Gold Yellow
                stringResource(R.string.duration_90_min) to "on_for_min_90" to Color(0xFFFF9800),   // Orange
                stringResource(R.string.duration_till_tomorrow) to "on_till_tomorrow" to Color(0xFFF44336)  // Red
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durations.forEach { (labelAndScript, color) ->
                    val (label, scriptId) = labelAndScript
                    Button(
                        onClick = { onDisableBlockEverything(scriptId) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = color,
                            contentColor = Color.White
                        )
                    ) {
                        Text(label)
                    }
                }
            }
        } else {
            Button(
                onClick = onBlockEverything,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.button_block))
            }
        }
    }
}

@Composable
private fun StatusCard(
    title: String,
    isEnabled: Boolean,
    enableText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isEnabled) Icons.Default.Check else Icons.Default.Close,
                contentDescription = if (isEnabled) "Enabled" else "Disabled",
                tint = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Text(enableText)
        }
    }
}

@Composable
private fun ConnectionStatusFooter(
    status: String?,
    isConnected: Boolean
) {
    if (status != null) {
        val backgroundColor = if (isConnected) {
            Color(0xFF4CAF50) // Green
        } else {
            Color(0xFFFF5252) // Red
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
