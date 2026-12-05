package com.replica.island

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.*

class NotificationListener : NotificationListenerService() {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        // Deteksi notifikasi media vs biasa
        val isMedia = sbn.notification.category == Notification.CATEGORY_TRANSPORT
        if (isMedia) {
            OverlayService.state.value = IslandState.Media(
                title = title,
                artist = text,
                isPlaying = true,
                packageName = sbn.packageName
            )
        } else {
            OverlayService.state.value = IslandState.Notif(
                appLabel = sbn.packageName.substringAfterLast('.'),
                title = title,
                text = text
            )
        }
        // Kembali ke idle setelah 4 detik (kecuali media)
        if (!isMedia) {
            scope.launch {
                delay(4000)
                if (OverlayService.state.value is IslandState.Notif)
                    OverlayService.state.value = IslandState.Idle
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (OverlayService.state.value is IslandState.Notif)
            OverlayService.state.value = IslandState.Idle
    }
}
