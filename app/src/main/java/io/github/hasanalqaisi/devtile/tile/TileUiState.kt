package io.github.hasanalqaisi.devtile.tile

import io.github.hasanalqaisi.devtile.data.DevSettingsRepository

/** What the Quick Settings tile shows. */
data class TileUiState(val active: Boolean, val subtitle: String) {
    companion object {
        fun from(settings: DevSettingsRepository) = TileUiState(
            active = settings.isFullyOn,
            subtitle = when {
                !settings.hasPermission -> "Tap to set up"
                settings.isFullyOn -> "On"
                settings.isDevOn -> "USB debugging off"
                else -> "Off"
            },
        )
    }
}
