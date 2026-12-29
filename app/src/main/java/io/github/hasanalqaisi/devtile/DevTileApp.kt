package io.github.hasanalqaisi.devtile

import android.app.Application
import io.github.hasanalqaisi.devtile.data.DevSettingsRepository
import io.github.hasanalqaisi.devtile.data.DeveloperPageChecker
import io.github.hasanalqaisi.devtile.data.SystemDevSettings
import io.github.hasanalqaisi.devtile.data.SystemDeveloperPageChecker

/** Creates the objects that the setup screen and the tile share. */
class DevTileApp : Application() {
    val settings: DevSettingsRepository by lazy { SystemDevSettings(this) }
    val developerPage: DeveloperPageChecker by lazy { SystemDeveloperPageChecker(this) }
}
