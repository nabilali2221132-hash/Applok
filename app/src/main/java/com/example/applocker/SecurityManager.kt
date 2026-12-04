package com.example.applocker

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurityManager(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "app_locker_secure_prefs",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isAppLocked(packageName: String): Boolean =
        prefs.getBoolean("locked_$packageName", false)

    fun toggleAppLock(packageName: String, locked: Boolean) {
        prefs.edit().putBoolean("locked_$packageName", locked).apply()
    }

    fun savePin(pin: String) {
        prefs.edit().putString("pin", pin).apply()
    }

    fun verifyPin(pin: String): Boolean =
        prefs.getString("pin", null) == pin

    fun savePattern(pattern: String) {
        prefs.edit().putString("pattern", pattern).apply()
    }

    fun verifyPattern(pattern: String): Boolean =
        prefs.getString("pattern", null) == pattern

    fun markPackageUnlocked(packageName: String) {
        prefs.edit().putString("last_unlocked", packageName).apply()
    }

    fun consumeUnlockedPackage(packageName: String): Boolean {
        val unlocked = prefs.getString("last_unlocked", null) == packageName
        if (unlocked) prefs.edit().remove("last_unlocked").apply()
        return unlocked
    }
}
