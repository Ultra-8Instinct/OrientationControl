package com.example.orientationcontrol.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.orientationcontrol.data.SettingsRepository
import com.example.orientationcontrol.service.OrientationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val settingsRepository = SettingsRepository(context)
            CoroutineScope(Dispatchers.Main).launch {
                val settings = settingsRepository.appSettings.first()
                if (settings.isServiceEnabled) {
                    val serviceIntent = Intent(context, OrientationService::class.java)
                    context.startForegroundService(serviceIntent)
                }
            }
        }
    }
}
