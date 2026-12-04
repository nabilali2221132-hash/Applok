package com.example.applocker

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.applocker.ui.PatternLockView
import java.util.concurrent.Executor

class LockScreenActivity : AppCompatActivity() {

    private lateinit var securityManager: SecurityManager
    private lateinit var executor: Executor
    private var targetPackage: String? = null
    private var isPinMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock_screen)

        securityManager = SecurityManager(this)
        executor = ContextCompat.getMainExecutor(this)
        targetPackage = intent.getStringExtra("TARGET_PACKAGE")

        val patternView = findViewById<PatternLockView>(R.id.patternLockView)
        val pinInput = findViewById<EditText>(R.id.etPinInput)
        val verifyPin = findViewById<Button>(R.id.btnVerifyPin)
        val biometricButton = findViewById<Button>(R.id.btnBiometricAuth)
        val switchMode = findViewById<Button>(R.id.btnSwitchMode)
        val status = findViewById<TextView>(R.id.tvLockStatus)

        patternView.onPatternCompleted = { pattern ->
            if (securityManager.verifyPattern(pattern)) {
                unlockTarget()
            } else {
                status.text = "النمط غير صحيح"
            }
        }

        verifyPin.setOnClickListener {
            if (securityManager.verifyPin(pinInput.text.toString())) {
                unlockTarget()
            } else {
                status.text = "الرمز غير صحيح"
            }
        }

        biometricButton.setOnClickListener {
            val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    unlockTarget()
                }
            })
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("فتح التطبيق")
                .setSubtitle("استخدم بصمتك للمتابعة")
                .setNegativeButtonText("إلغاء")
                .build()
            prompt.authenticate(info)
        }

        switchMode.setOnClickListener {
            isPinMode = !isPinMode
            patternView.visibility = if (isPinMode) View.GONE else View.VISIBLE
            pinInput.visibility = if (isPinMode) View.VISIBLE else View.GONE
            verifyPin.visibility = if (isPinMode) View.VISIBLE else View.GONE
            switchMode.text = if (isPinMode) "التبديل إلى النمط" else "التبديل إلى رمز PIN"
        }
    }

    private fun unlockTarget() {
        targetPackage?.let { securityManager.markPackageUnlocked(it) }
        finish()
    }
}
