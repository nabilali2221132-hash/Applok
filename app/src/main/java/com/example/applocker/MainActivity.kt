package com.example.applocker

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var securityManager: SecurityManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        securityManager = SecurityManager(this)
        val grantPermissions = findViewById<Button>(R.id.btnGrantPermissions)
        val startService = findViewById<Button>(R.id.btnStartService)
        val savePin = findViewById<Button>(R.id.btnSavePin)
        val pinInput = findViewById<EditText>(R.id.etNewPin)
        val recyclerView = findViewById<RecyclerView>(R.id.rvApps)

        recyclerView.layoutManager = LinearLayoutManager(this)
        val apps = packageManager.getInstalledApplications(0)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        recyclerView.adapter = AppListAdapter(apps, packageManager, securityManager)

        grantPermissions.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
            if (!hasUsageStatsPermission()) {
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        }

        startService.setOnClickListener {
            if (!Settings.canDrawOverlays(this) || !hasUsageStatsPermission()) {
                Toast.makeText(this, "يرجى منح جميع الأذونات أولاً", Toast.LENGTH_LONG).show()
            } else {
                val serviceIntent = Intent(this, AppMonitorService::class.java)
                startForegroundService(serviceIntent)
                Toast.makeText(this, "تم تشغيل الحماية", Toast.LENGTH_SHORT).show()
            }
        }

        savePin.setOnClickListener {
            val pin = pinInput.text.toString()
            if (pin.length >= 4) {
                securityManager.savePin(pin)
                Toast.makeText(this, "تم حفظ الرمز", Toast.LENGTH_SHORT).show()
                pinInput.text.clear()
            } else {
                Toast.makeText(this, "يجب أن يتكون الرمز من 4 أرقام على الأقل", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
