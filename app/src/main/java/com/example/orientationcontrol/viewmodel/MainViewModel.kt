package com.example.orientationcontrol.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.orientationcontrol.data.AppSettings
import com.example.orientationcontrol.data.SettingsRepository
import com.example.orientationcontrol.service.OrientationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    private val _hasOverlayPermission = MutableStateFlow(false)
    val hasOverlayPermission = _hasOverlayPermission.asStateFlow()

    private val _hasWriteSettingsPermission = MutableStateFlow(false)
    val hasWriteSettingsPermission = _hasWriteSettingsPermission.asStateFlow()

    val appSettings = settingsRepository.appSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings(false, 0, 1, setOf(0, 1, 2, 3))
    )

    fun updatePermissionsState(context: Context) {
        viewModelScope.launch {
            _hasOverlayPermission.value = Settings.canDrawOverlays(context)
            _hasWriteSettingsPermission.value = Settings.System.canWrite(context)
        }
    }

    fun onServiceEnabledChanged(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateIsServiceEnabled(isEnabled)
            if (isEnabled) {
                startService()
            } else {
                stopService()
            }
        }
    }

    fun onSingleClickPrimaryChanged(orientation: Int) {
        viewModelScope.launch {
            settingsRepository.updateSingleClickPrimary(orientation)
        }
    }

    fun onSingleClickSecondaryChanged(orientation: Int) {
        viewModelScope.launch {
            settingsRepository.updateSingleClickSecondary(orientation)
        }
    }

    fun onAllowedOrientationsChanged(orientations: Set<Int>) {
        viewModelScope.launch {
            settingsRepository.updateAllowedOrientations(orientations)
        }
    }

    private fun startService() {
        val context = getApplication<Application>().applicationContext
        val intent = Intent(context, OrientationService::class.java)
        context.startForegroundService(intent)
    }

    private fun stopService() {
        val context = getApplication<Application>().applicationContext
        val intent = Intent(context, OrientationService::class.java)
        context.stopService(intent)
    }
}
