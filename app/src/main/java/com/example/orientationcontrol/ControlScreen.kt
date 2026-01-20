package com.example.orientationcontrol

import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.orientationcontrol.viewmodel.MainViewModel

val orientationOptions = mapOf(
    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT to "Portrait",
    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE to "Landscape",
    ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT to "Reverse Portrait",
    ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE to "Reverse Landscape"
)

@Composable
fun ControlScreen(viewModel: MainViewModel) {
    val appSettings by viewModel.appSettings.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable Service")
                Switch(
                    checked = appSettings.isServiceEnabled,
                    onCheckedChange = { viewModel.onServiceEnabledChanged(it) }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Single-Click Toggle")
            OrientationDropdown(
                label = "Primary",
                selectedValue = appSettings.singleClickPrimary,
                onValueChange = { viewModel.onSingleClickPrimaryChanged(it) }
            )
            OrientationDropdown(
                label = "Secondary",
                selectedValue = appSettings.singleClickSecondary,
                onValueChange = { viewModel.onSingleClickSecondaryChanged(it) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Allowed Auto-Rotation")
            AllowedOrientationsCheckboxes(
                allowedOrientations = appSettings.allowedOrientations,
                onAllowedOrientationsChanged = { viewModel.onAllowedOrientationsChanged(it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrientationDropdown(label: String, selectedValue: Int, onValueChange: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            modifier = Modifier.menuAnchor(),
            readOnly = true,
            value = orientationOptions[selectedValue] ?: "",
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            orientationOptions.forEach { (orientation, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onValueChange(orientation)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun AllowedOrientationsCheckboxes(
    allowedOrientations: Set<Int>,
    onAllowedOrientationsChanged: (Set<Int>) -> Unit
) {
    Column {
        orientationOptions.forEach { (orientation, name) ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = allowedOrientations.contains(orientation),
                    onCheckedChange = { isChecked ->
                        val newSet = allowedOrientations.toMutableSet()
                        if (isChecked) {
                            newSet.add(orientation)
                        } else {
                            newSet.remove(orientation)
                        }
                        onAllowedOrientationsChanged(newSet)
                    }
                )
                Text(name)
            }
        }
    }
}
