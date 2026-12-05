package com.replica.island

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var hasOverlay by remember { mutableStateOf(Settings.canDrawOverlays(this)) }
                var hasNotif by remember {
                    mutableStateOf(
                        Settings.Secure.getString(contentResolver,
                            "enabled_notification_listeners")?.contains(packageName) == true
                    )
                }

                Column(Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    Text("Replica Island", style = MaterialTheme.typography.headlineMedium)
                    Text("Izinkan akses agar Dynamic Island bisa tampil di atas aplikasi lain.",
                        style = MaterialTheme.typography.bodyMedium)

                    Button(onClick = {
                        startActivity(Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")))
                    }) { Text(if (hasOverlay) "✅ Izin Overlay aktif" else "Berikan Izin Overlay") }

                    Button(onClick = {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }) { Text(if (hasNotif) "✅ Akses Notifikasi aktif" else "Berikan Akses Notifikasi") }

                    Button(onClick = {
                        startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                    }, enabled = hasOverlay) { Text("Mulai Dynamic Island") }

                    Button(onClick = {
                        stopService(Intent(this@MainActivity, OverlayService::class.java))
                    }) { Text("Hentikan") }
                }
            }
        }
    }
}
