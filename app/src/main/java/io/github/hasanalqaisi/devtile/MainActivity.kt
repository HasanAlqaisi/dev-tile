package io.github.hasanalqaisi.devtile

import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.quicksettings.TileService
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import io.github.hasanalqaisi.devtile.data.developerPageIntent
import io.github.hasanalqaisi.devtile.setup.SetupEvent
import io.github.hasanalqaisi.devtile.setup.SetupScreen
import io.github.hasanalqaisi.devtile.setup.SetupViewModel
import kotlinx.coroutines.launch

/**
 * Hosts the setup screen and receives long-presses on the tile.
 * The UI is in [SetupScreen] and the decisions are in [SetupViewModel]; this class connects them
 * to Android: it opens other pages and asks the system to add the tile.
 */
class MainActivity : ComponentActivity() {
    private val viewModel: SetupViewModel by viewModels { SetupViewModel.Factory }
    private lateinit var screen: SetupScreen

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen = SetupScreen(this, onAddTile = ::requestTile)
        setContentView(screen.root)
        lifecycleScope.launch { viewModel.state.collect(screen::render) }
        // Not tied to the started state: the developer page opens while a Settings page covers this one.
        lifecycleScope.launch { viewModel.events.collect(::handle) }
        if (savedInstanceState == null) handleLongPress(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLongPress(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun handleLongPress(intent: Intent) {
        if (intent.action == TileService.ACTION_QS_TILE_PREFERENCES) viewModel.onTileLongPressed()
    }

    private fun handle(event: SetupEvent) {
        if (isFinishing) return
        when (event) {
            // The old request-code call is kept because finishActivity() needs it to close the page.
            SetupEvent.ShowRefreshPage -> @Suppress("DEPRECATION") startActivityForResult(
                Intent(Settings.ACTION_DEVICE_INFO_SETTINGS), REQUEST_REFRESH
            )
            SetupEvent.OpenDeveloperPage -> {
                openDeveloperPage()
                finishActivity(REQUEST_REFRESH)
            }
        }
    }

    private fun openDeveloperPage() {
        try {
            startActivity(developerPageIntent())
            finish()
        } catch (e: ActivityNotFoundException) {
            screen.showDeveloperPageMissing()
        }
    }

    private fun requestTile() {
        if (Build.VERSION.SDK_INT < 33) return
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, DevTileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_tile),
            mainExecutor,
        ) { result ->
            if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                screen.showTileAlreadyAdded()
            }
        }
    }

    private companion object {
        const val REQUEST_REFRESH = 1
    }
}
