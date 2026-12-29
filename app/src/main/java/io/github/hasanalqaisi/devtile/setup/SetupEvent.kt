package io.github.hasanalqaisi.devtile.setup

/** Something the setup screen has to do once. */
sealed interface SetupEvent {
    /** Show a Settings sub-page, which makes Settings enable its Developer options page. */
    data object ShowRefreshPage : SetupEvent

    /** Open Developer options and close this screen. */
    data object OpenDeveloperPage : SetupEvent
}
