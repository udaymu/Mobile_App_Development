package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.macro.MacroRepository
import com.example.myapplication.util.OverlayPermissionHelper
import com.example.myapplication.service.OverlayService
import com.example.myapplication.service.TouchMacroAccessibilityService
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private var overlayGranted by mutableStateOf(false)
    private var accessibilityGranted by mutableStateOf(false)
    private var overlayRunning by mutableStateOf(false)
    private var stepCount by mutableStateOf(0)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
        refreshState()

        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        overlayGranted = overlayGranted,
                        accessibilityGranted = accessibilityGranted,
                        overlayRunning = overlayRunning,
                        stepCount = stepCount,
                        onGrantOverlay = { openOverlaySettings() },
                        onGrantAccessibility = { openAccessibilitySettings() },
                        onToggleOverlay = { toggleOverlay() },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }

    private fun refreshState() {
        overlayGranted = Settings.canDrawOverlays(this)
        accessibilityGranted = TouchMacroAccessibilityService.isConnected
        overlayRunning = OverlayService.isRunning
        stepCount = MacroRepository(this).loadSteps().size
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun openOverlaySettings() {
        OverlayPermissionHelper.openSettings(this)
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun toggleOverlay() {
        if (overlayRunning) {
            OverlayService.stop(this)
        } else {
            OverlayService.start(this)
        }
        refreshState()
    }
}

@Composable
private fun MainScreen(
    modifier: Modifier = Modifier,
    overlayGranted: Boolean,
    accessibilityGranted: Boolean,
    overlayRunning: Boolean,
    stepCount: Int,
    onGrantOverlay: () -> Unit,
    onGrantAccessibility: () -> Unit,
    onToggleOverlay: () -> Unit,
) {
    val ready = overlayGranted && accessibilityGranted

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Text(
            text = when {
                overlayRunning -> stringResource(R.string.status_overlay_running)
                ready -> stringResource(R.string.status_ready)
                else -> stringResource(R.string.status_need_permissions)
            },
            style = MaterialTheme.typography.bodyLarge,
        )

        PermissionCard(
            title = stringResource(R.string.permission_overlay_title),
            description = stringResource(R.string.permission_overlay_desc),
            extraHint = stringResource(R.string.permission_overlay_manual),
            granted = overlayGranted,
            onGrant = onGrantOverlay,
        )

        PermissionCard(
            title = stringResource(R.string.permission_accessibility_title),
            description = stringResource(R.string.permission_accessibility_desc),
            granted = accessibilityGranted,
            onGrant = onGrantAccessibility,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.steps_recorded, stepCount),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "1. Grant both permissions\n2. Start floating controls\n3. Open another app\n4. Tap Record, perform touches, Stop, then Replay",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Button(
            onClick = onToggleOverlay,
            enabled = ready,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (overlayRunning) {
                    stringResource(R.string.btn_stop_overlay)
                } else {
                    stringResource(R.string.btn_start_overlay)
                },
            )
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
    onGrant: () -> Unit,
    extraHint: String? = null,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (granted) "✓" else "✗",
                    color = if (granted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
            if (!granted && extraHint != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = extraHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!granted) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onGrant) {
                    Text(stringResource(R.string.btn_grant))
                }
            }
        }
    }
}
