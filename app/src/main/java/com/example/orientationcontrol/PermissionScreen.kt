package com.example.orientationcontrol

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.orientationcontrol.viewmodel.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsState()
    val hasWriteSettingsPermission by viewModel.hasWriteSettingsPermission.collectAsState()

    if (hasOverlayPermission && hasWriteSettingsPermission) {
        ControlScreen(viewModel = viewModel)
    } else {
        PermissionRequestScreen(
            hasOverlayPermission = hasOverlayPermission,
            hasWriteSettingsPermission = hasWriteSettingsPermission,
            onGrantOverlayPermission = {
                val context = LocalContext.current
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            },
            onGrantWriteSettingsPermission = {
                val context = LocalContext.current
                val intent = Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }
        )
    }
}

@Composable
fun PermissionRequestScreen(
    hasOverlayPermission: Boolean,
    hasWriteSettingsPermission: Boolean,
    onGrantOverlayPermission: () -> Unit,
    onGrantWriteSettingsPermission: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!hasOverlayPermission) {
                Text("This app needs permission to display over other apps to show the floating button.")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onGrantOverlayPermission) {
                    Text("Grant Overlay Permission")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (!hasWriteSettingsPermission) {
                Text("This app needs permission to modify system settings to control screen orientation.")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onGrantWriteSettingsPermission) {
                    Text("Grant Write Settings Permission")
                }
            }
        }
    }
}