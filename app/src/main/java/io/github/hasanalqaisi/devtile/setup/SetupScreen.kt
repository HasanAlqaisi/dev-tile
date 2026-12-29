package io.github.hasanalqaisi.devtile.setup

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** All the UI of the setup screen: its layout, its texts and its messages. */
class SetupScreen(private val context: Context, onAddTile: () -> Unit) {
    private val pad = (20 * context.resources.displayMetrics.density).toInt()
    private val adbCommand =
        "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"

    private val status = text("")
    private val grantSection = column().apply {
        addView(text("Connect the phone to a computer with USB debugging on, then run this command:"))
        addView(text(adbCommand).apply {
            typeface = Typeface.MONOSPACE
            textSize = 14f
            setTextIsSelectable(true)
        })
        addView(button("Copy command", ::copyCommand))
        addView(text("After running the command, close this app and open it again to finish setup."))
    }
    private val addTile = button("Add tile to Quick Settings", onAddTile)

    val root: View = ScrollView(context).apply {
        fitsSystemWindows = true
        addView(column().apply {
            setPadding(pad, pad, pad, pad)
            addView(status)
            addView(grantSection)
            addView(addTile)
        })
    }

    fun render(state: SetupUiState) {
        status.text = when {
            !state.ready -> NOT_READY
            state.showManualTileHint -> "$READY\n\n$MANUAL_TILE_HINT"
            else -> READY
        }
        grantSection.visibility = if (state.showGrantSteps) View.VISIBLE else View.GONE
        addTile.visibility = if (state.showAddTileButton) View.VISIBLE else View.GONE
    }

    fun showTileAlreadyAdded() = toast("The tile is already added")

    fun showDeveloperPageMissing() = toast("Couldn't open Developer options")

    private fun copyCommand() {
        context.getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText("adb command", adbCommand))
    }

    private fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_LONG).show()

    private fun column() = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

    private fun text(value: String) = TextView(context).apply {
        text = value
        textSize = 16f
        setPadding(0, pad / 2, 0, pad / 2)
    }

    private fun button(label: String, onClick: () -> Unit) = Button(context).apply {
        text = label
        isAllCaps = false
        setOnClickListener { onClick() }
    }

    private companion object {
        const val READY =
            "Ready. Tap the Dev mode tile in Quick Settings to turn Developer options and USB debugging on or off."
        const val NOT_READY =
            "One step left: allow this app to change developer settings. You only do this once."
        const val MANUAL_TILE_HINT =
            "To add it, open Quick Settings, tap the edit pencil and drag in Dev mode."
    }
}
