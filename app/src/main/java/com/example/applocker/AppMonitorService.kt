package com.example.applocker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class AppMonitorService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var securityManager: SecurityManager
    private var lastUnlockedPackage: String? = null

    private val checkRunnable = object : Runnable {
        override fun run() {
            val foregroundApp = getForegroundPackageName()
            if (foregroundApp != null && foregroundApp != packageName) {
                if (securityManager.isAppLocked(foregroundApp)) {
                    if (foregroundApp != lastUnlockedPackage) {
                        if (securityManager.consumeUnlockedPackage(foregroundApp)) {
                            lastUnlockedPackage = foregroundApp
                        } else {
                            val lockIntent = Intent(this@AppMonitorService, LockScreenActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                putExtra("TARGET_PACKAGE", foregroundApp)
                            }
                            startActivity(lockIntent)
                        }
                    }
                } else {
                    lastUnlockedPackage = null
                }
            }
            handler.postDelayed(this, 400)
        }
    }

    override fun onCreate() {
        super.onCreate()
        securityManager = SecurityManager(this)
        startForeground(101, createNotification())
        handler.post(checkRunnable)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun getForegroundPackageName(): String? {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val events = usageStatsManager.queryEvents(endTime - 1000, endTime)
        val event = UsageEvents.Event()
        var foregroundPackage: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                foregroundPackage = event.packageName
            }
        }
        return foregroundPackage
    }

    private fun createNotification(): Notification {
        val channelId = "app_locker_service"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "App Locker Service", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("AppLocker Pro")
            .setContentText("حماية التطبيقات قيد التشغيل")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacks(checkRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
