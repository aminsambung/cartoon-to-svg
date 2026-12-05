package com.replica.island

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.*
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.flow.MutableStateFlow

class OverlayService : Service() {
    companion object {
        val state = MutableStateFlow<IslandState>(IslandState.Idle)
        const val CHANNEL_ID = "island_channel"
    }

    private lateinit var wm: WindowManager
    private lateinit var view: ComposeView

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(1, buildNotification())

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        view = ComposeView(this).apply {
            setContent { IslandOverlay(state) }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 24
        }
        wm.addView(view, params)
    }

    private fun createChannel() {
        val ch = NotificationChannel(CHANNEL_ID, "Island Service",
            NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    private fun buildNotification() =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Replica Island aktif")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()

    override fun onStartCommand(i: Intent?, f: Int, s: Int) = START_STICKY
    override fun onBind(i: Intent?) = null
    override fun onDestroy() {
        if (::view.isInitialized) wm.removeView(view)
        super.onDestroy()
    }
}
