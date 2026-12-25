package com.newtty.tunes.ui.lockscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * Optional lock screen. Android only lets a background app open it with
 * "Display over other apps" allowed, so it is off until the listener asks.
 */
object LockScreen {
    private const val PREFS = "newtty_lock_screen"
    private const val KEY = "enabled"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun isEnabled(context: Context) = prefs(context).getBoolean(KEY, false)
    fun setEnabled(context: Context, value: Boolean) = prefs(context).edit().putBoolean(KEY, value).apply()

    /** Called by the playback service; the caller unregisters the receiver. */
    fun register(context: Context): BroadcastReceiver {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val playing = c.getSystemService(AudioManager::class.java)?.isMusicActive == true
                if (!playing || !isEnabled(c) || !Settings.canDrawOverlays(c)) return
                runCatching {
                    c.startActivity(Intent(c, LockScreenActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED)
        return receiver
    }
}

@Composable
fun LockScreenSettingRow() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(LockScreen.isEnabled(context)) }
    var allowed by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = Settings.canDrawOverlays(context) }
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Newtty Tunes lock screen", style = MaterialTheme.typography.titleMedium)
            Text(
                if (enabled && !allowed) "Allow \"Display over other apps\" to finish turning it on"
                else "Show a music screen when the phone locks during playback",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = {
                enabled = it
                LockScreen.setEnabled(context, it)
                if (it && !Settings.canDrawOverlays(context)) {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)),
                        )
                    }
                }
            },
        )
    }
}

/** Offers the lock screen once, so it does not sit unnoticed in Settings. */
@Composable
fun LockScreenPrompt() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("newtty_lock_screen", Context.MODE_PRIVATE) }
    var show by remember { mutableStateOf(!prefs.getBoolean("asked", false) && !LockScreen.isEnabled(context)) }
    if (!show) return
    fun close() {
        prefs.edit().putBoolean("asked", true).apply()
        show = false
    }
    AlertDialog(
        onDismissRequest = { close() },
        title = { Text("Turn on the music lock screen?") },
        text = { Text("Album art and controls when your phone locks during a song. Android will ask you to allow \"Display over other apps\".") },
        confirmButton = {
            TextButton(onClick = {
                close()
                LockScreen.setEnabled(context, true)
                if (!Settings.canDrawOverlays(context)) {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)),
                        )
                    }
                }
            }) { Text("Turn on") }
        },
        dismissButton = { TextButton(onClick = { close() }) { Text("Not now") } },
    )
}
