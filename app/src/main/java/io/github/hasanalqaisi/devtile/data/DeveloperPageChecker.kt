package io.github.hasanalqaisi.devtile.data

import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Tells whether Settings will show its Developer options page right now. */
fun interface DeveloperPageChecker {
    fun isReady(): Boolean
}

fun developerPageIntent() = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)

class SystemDeveloperPageChecker(private val context: Context) : DeveloperPageChecker {
    override fun isReady(): Boolean {
        val page = developerPageIntent().resolveActivityInfo(context.packageManager, 0) ?: return true
        return !page.name.endsWith("DevelopmentSettingsDisabledActivity")
    }
}
