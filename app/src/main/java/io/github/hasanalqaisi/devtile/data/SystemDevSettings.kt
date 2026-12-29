package io.github.hasanalqaisi.devtile.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings

/** Reads and writes the real settings of the phone. */
class SystemDevSettings(private val context: Context) : DevSettingsRepository {
    private val resolver get() = context.contentResolver
    private val prefs get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override val hasPermission
        get() = context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    override val isDevOn get() = read(DEV)
    override val isUsbOn get() = read(USB)

    override fun set(on: Boolean) {
        if (on) {
            write(DEV, 1)
            write(USB, 1)
            if (prefs.getBoolean(RESTORE_WIFI, false)) {
                write(WIFI, 1)
                prefs.edit().remove(RESTORE_WIFI).apply()
            }
        } else {
            // Wireless debugging goes off too, as it does when Settings turns developer options off.
            // Remember whether it was on, so that turning on again can bring it back.
            val wifiOn = read(WIFI)
            prefs.edit().putBoolean(RESTORE_WIFI, wifiOn).apply()
            if (wifiOn) write(WIFI, 0)
            write(USB, 0)
            write(DEV, 0)
        }
    }

    override fun watch(listener: () -> Unit): AutoCloseable {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = listener()
        }
        listOf(DEV, USB).forEach {
            resolver.registerContentObserver(Settings.Global.getUriFor(it), false, observer)
        }
        return AutoCloseable { resolver.unregisterContentObserver(observer) }
    }

    private fun read(key: String) = Settings.Global.getInt(resolver, key, 0) == 1

    private fun write(key: String, value: Int) {
        Settings.Global.putInt(resolver, key, value)
    }

    private companion object {
        const val DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED
        const val USB = Settings.Global.ADB_ENABLED
        const val WIFI = "adb_wifi_enabled"

        const val PREFS = "dev_settings"
        const val RESTORE_WIFI = "restore_wifi"
    }
}
