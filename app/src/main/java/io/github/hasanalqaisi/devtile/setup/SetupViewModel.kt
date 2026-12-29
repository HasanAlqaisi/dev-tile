package io.github.hasanalqaisi.devtile.setup

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.hasanalqaisi.devtile.DevTileApp
import io.github.hasanalqaisi.devtile.data.DevSettingsRepository
import io.github.hasanalqaisi.devtile.data.DeveloperPageChecker
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SetupViewModel(
    private val settings: DevSettingsRepository,
    private val developerPage: DeveloperPageChecker,
    canAddTileFromApp: Boolean,
) : ViewModel() {
    private val _state = MutableStateFlow(SetupUiState(settings.hasPermission, canAddTileFromApp))
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    private val _events = Channel<SetupEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** The permission is granted from a computer, so look again each time the screen comes back. */
    fun refresh() = _state.update { it.copy(ready = settings.hasPermission) }

    fun onTileLongPressed() {
        // With developer options off there is no page to open, so the setup screen stays up instead.
        if (!settings.hasPermission || !settings.isDevOn) return
        if (developerPage.isReady()) {
            _events.trySend(SetupEvent.OpenDeveloperPage)
            return
        }
        // Settings keeps its developer page disabled until one of its sub-pages has opened since
        // the value changed. Show one briefly, then move on to the developer page.
        _events.trySend(SetupEvent.ShowRefreshPage)
        viewModelScope.launch {
            repeat(REFRESH_ATTEMPTS) {
                delay(REFRESH_INTERVAL_MS)
                if (developerPage.isReady()) {
                    _events.trySend(SetupEvent.OpenDeveloperPage)
                    return@launch
                }
            }
        }
    }

    companion object {
        const val REFRESH_ATTEMPTS = 20
        const val REFRESH_INTERVAL_MS = 100L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DevTileApp
                SetupViewModel(app.settings, app.developerPage, Build.VERSION.SDK_INT >= 33)
            }
        }
    }
}
