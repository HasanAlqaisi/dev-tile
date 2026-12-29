package io.github.hasanalqaisi.devtile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import io.github.hasanalqaisi.devtile.tile.TileUiState

class DevTileService : TileService() {
    private val settings get() = (application as DevTileApp).settings
    private var watch: AutoCloseable? = null

    override fun onStartListening() {
        watch?.close()
        watch = settings.watch(::render)
        render()
    }

    override fun onStopListening() {
        watch?.close()
        watch = null
    }

    override fun onClick() {
        if (!settings.hasPermission) {
            openSetup()
            return
        }
        val turnOn = !settings.isFullyOn
        // Turning debugging on needs an unlocked phone; turning it off is always allowed.
        if (turnOn && isLocked) unlockAndRun { apply(true) } else apply(turnOn)
    }

    private fun apply(on: Boolean) {
        try {
            settings.set(on)
        } catch (e: SecurityException) {
            Toast.makeText(this, "This phone blocked the change", Toast.LENGTH_LONG).show()
        }
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        val state = TileUiState.from(settings)
        tile.state = if (state.active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.subtitle = state.subtitle
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openSetup() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
