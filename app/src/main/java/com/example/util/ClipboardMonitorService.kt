package com.example.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.ClipRepository
import com.example.data.ClipVaultDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ClipboardMonitorService : Service() {

    private lateinit var clipboardManager: ClipboardManager
    private lateinit var repository: ClipRepository
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        checkAndSaveClipboard()
    }

    override fun onCreate() {
        super.onCreate()
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val db = ClipVaultDatabase.getDatabase(applicationContext)
        repository = ClipRepository(db.clipDao(), applicationContext)

        clipboardManager.addPrimaryClipChangedListener(clipListener)

        createNotificationChannel()
        try {
            startForeground(NOTIFICATION_ID, buildNotification())
        } catch (e: Exception) {
            // Fallback for when foreground starting is restricted
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(NOTIFICATION_ID, buildNotification())
        } catch (e: Exception) {
            // Ignore notification updates errors
        }
        return START_STICKY
    }

    private fun checkAndSaveClipboard() {
        val prefs = getSharedPreferences("clipvault_prefs", Context.MODE_PRIVATE)
        val autoCapture = prefs.getBoolean("auto_capture_enabled", true)
        val incognito = prefs.getBoolean("incognito_mode", false)

        if (autoCapture && !incognito) {
            val text = ClipboardHelper.getPrimaryClipText(this)
            if (text != null) {
                serviceScope.launch {
                    repository.saveCapturedText(text, sourceApp = "Background Auto Sync")
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            clipboardManager.removePrimaryClipChangedListener(clipListener)
        } catch (e: Exception) {
            // Ignore if listener wasn't registered or failed
        }
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Clipboard Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors clipboard for automatic saving on-device"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val prefs = getSharedPreferences("clipvault_prefs", Context.MODE_PRIVATE)
        val autoCapture = prefs.getBoolean("auto_capture_enabled", true)
        val incognito = prefs.getBoolean("incognito_mode", false)

        val text = when {
            incognito -> "Incognito Mode Active - Saving is paused"
            !autoCapture -> "Auto-Sync Paused"
            else -> "Secured on-device • Monitoring clipboard"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ClipVault Clipboard Shield")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "clipboard_monitor_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
