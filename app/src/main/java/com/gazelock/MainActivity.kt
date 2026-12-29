package com.gazelock

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.rememberPermissionsState
import com.google.accompanist.permissions.isRuntimePermitted
import com.gazelock.ui.theme.GazeLockTheme
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request permissions
        val permissions = listOf(
            Manifest.permission.CAMERA,
            android.Manifest.permission.USE_FINGERPRINT
        )

        val permissionState = rememberPermissionsState(permissions)

        permissionState.launchPermissionRequest()

        enableEdgeToEdge()
        setContent {
            GazeLockTheme {
                AppScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Request permission again after resume
        if (permissionState.isActive) {
            val currentPermissions = permissionState.requiredPermissions
            val hasPermissions = currentPermissions.all {
                ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
            }

            if (!hasPermissions) {
                permissionState.launchPermissionRequest()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppScreen() {
    var isEyeTrackingEnabled by remember { mutableStateOf(false) }
    var isGazeNavigationEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GazeLock", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Welcome to GazeLock",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Eye-tracking based secure authentication",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Features Section
            FeatureCard(
                title = "Eye-Print Authentication",
                description = "Unique iris texture and eye movement patterns",
                enabled = isEyeTrackingEnabled,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Vision,
                        contentDescription = "Eye tracking",
                        tint = if (isEyeTrackingEnabled) Color.White else Color.Gray
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            FeatureCard(
                title = "Gaze Navigation",
                description = "Navigate menus by looking at options",
                enabled = isGazeNavigationEnabled,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Mouse,
                        contentDescription = "Gaze navigation",
                        tint = if (isGazeNavigationEnabled) Color.White else Color.Gray
                    )
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Status Section
            StatusCard(
                status = if (isEyeTrackingEnabled && isGazeNavigationEnabled) {
                    "All systems operational"
                } else {
                    "Features not enabled"
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Settings Section
            SettingsSection(
                isEyeTrackingEnabled = isEyeTrackingEnabled,
                setIsEyeTrackingEnabled = { isEyeTrackingEnabled = true },
                isGazeNavigationEnabled = isGazeNavigationEnabled,
                setIsGazeNavigationEnabled = { isGazeNavigationEnabled = true }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Privacy Notice
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Privacy Notice",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "All eye-tracking data is processed locally on your device. No data is sent to the cloud unless explicitly enabled.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    description: String,
    enabled: Boolean,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!enabled) {
                    Text(
                        text = "Settings required",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(status: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (status == "All systems operational") {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = if (status == "All systems operational") {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun SettingsSection(
    isEyeTrackingEnabled: Boolean,
    setIsEyeTrackingEnabled: (Boolean) -> Unit,
    isGazeNavigationEnabled: Boolean,
    setIsGazeNavigationEnabled: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            SwitchRow(
                title = "Eye-Tracking Authentication",
                description = "Enable eye-tracking for secure login",
                checked = isEyeTrackingEnabled,
                onCheckedChange = setIsEyeTrackingEnabled
            )

            Spacer(modifier = Modifier.height(16.dp))

            SwitchRow(
                title = "Gaze Navigation",
                description = "Navigate UI by looking at elements",
                checked = isGazeNavigationEnabled,
                onCheckedChange = setIsGazeNavigationEnabled
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = description,
            modifier = Modifier.weight(2f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
