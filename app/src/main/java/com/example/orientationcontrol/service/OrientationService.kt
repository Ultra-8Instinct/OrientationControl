package com.example.orientationcontrol.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.PixelFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.Surface
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.example.orientationcontrol.data.SettingsRepository
import com.example.orientationcontrol.ui.composable.FloatingButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

class OrientationService : LifecycleService() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingButtonView: ComposeView
    private lateinit var sensorManager: SensorManager
    private lateinit var settingsRepository: SettingsRepository

    private var expanded by mutableStateOf(false)
    private var lastOrientation: Int? = null

    companion object {
        private const val SENSOR_THRESHOLD = 7.5f
        private const val SENSOR_HYSTERESIS = 1.0f
    }

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            event ?: return
            val x = event.values[0]
            val y = event.values[1]

            val newOrientation = getOrientation(x, y)

            if (newOrientation != null && newOrientation != lastOrientation) {
                CoroutineScope(Dispatchers.Main).launch {
                    val settings = settingsRepository.appSettings.first()
                    if (settings.allowedOrientations.contains(newOrientation)) {
                        setOrientation(newOrientation, true)
                        lastOrientation = newOrientation
                    }
                }
            }
        }

        private fun getOrientation(x: Float, y: Float): Int? {
            val h = SENSOR_HYSTERESIS
            val t = SENSOR_THRESHOLD
            if (lastOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || lastOrientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
                if (abs(x) > t) {
                    if (x > 0) return ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                    if (x < 0) return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                }
            }
            if (lastOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE || lastOrientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE) {
                 if (abs(y) > t) {
                    if (y > 0) return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    if (y < 0) return ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
                }
            }
            if(lastOrientation == null) {
                if (abs(x) > t + h) {
                    if (x > 0) return ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                    if (x < 0) return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                }
                if (abs(y) > t + h) {
                    if (y > 0) return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    if (y < 0) return ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
                }
            }
            return null
        }


        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        settingsRepository = SettingsRepository(this)

        floatingButtonView = ComposeView(this).apply {
            setContent {
                FloatingButton(
                    onSingleClick = { onSingleClick() },
                    onLongPress = { onLongPress() },
                    onDrag = { onDrag(it) },
                    onOrientationSelected = { setOrientation(it, false) },
                    expanded = expanded
                )
            }
        }
        startForeground(1, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        addFloatingButton()
        CoroutineScope(Dispatchers.Main).launch {
            settingsRepository.appSettings.collect { settings ->
                if (settings.isServiceEnabled) {
                    sensorManager.registerListener(
                        sensorListener,
                        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                        SensorManager.SENSOR_DELAY_NORMAL
                    )
                } else {
                    sensorManager.unregisterListener(sensorListener)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        removeFloatingButton()
        sensorManager.unregisterListener(sensorListener)
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    private fun addFloatingButton() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }
        windowManager.addView(floatingButtonView, params)
    }

    private fun removeFloatingButton() {
        if (floatingButtonView.isAttachedToWindow) {
            windowManager.removeView(floatingButtonView)
        }
    }

    private fun createNotification(): Notification {
        val channelId = "orientation_service_channel"
        val channel = NotificationChannel(
            channelId,
            "Orientation Service",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Orientation Control")
            .setContentText("Service is running.")
            .setSmallIcon(android.R.drawable.ic_menu_rotate)
            .build()
    }

    private fun onSingleClick() {
        CoroutineScope(Dispatchers.Main).launch {
            val settings = settingsRepository.appSettings.first()
            val currentOrientation = Settings.System.getInt(contentResolver, Settings.System.USER_ROTATION)
            val newOrientation = if (currentOrientation == settings.singleClickPrimary) {
                settings.singleClickSecondary
            } else {
                settings.singleClickPrimary
            }
            setOrientation(newOrientation, false)
        }
    }

    private fun onLongPress() {
        expanded = !expanded
    }

    private fun onDrag(offset: androidx.compose.ui.unit.IntOffset) {
        val params = floatingButtonView.layoutParams as WindowManager.LayoutParams
        params.x = offset.x
        params.y = offset.y
        windowManager.updateViewLayout(floatingButtonView, params)
    }

    private fun setOrientation(orientation: Int, fromSensor: Boolean) {
        if (fromSensor) {
            Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1)
        } else {
            Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
            Settings.System.putInt(contentResolver, Settings.System.USER_ROTATION, orientation)
        }
        expanded = false
    }
}