package io.github.hasanalqaisi.devtile.setup

/** Everything the setup screen needs to draw itself. */
data class SetupUiState(
    /** The app is allowed to change developer settings. */
    val ready: Boolean,
    /** This Android version lets an app offer its own tile (Android 13 and newer). */
    val canAddTileFromApp: Boolean,
) {
    val showGrantSteps get() = !ready
    val showAddTileButton get() = ready && canAddTileFromApp
    val showManualTileHint get() = ready && !canAddTileFromApp
}
