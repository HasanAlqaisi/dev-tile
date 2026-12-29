package io.github.hasanalqaisi.devtile.data

/** The developer settings this app reads and changes. */
interface DevSettingsRepository {
    val hasPermission: Boolean
    val isDevOn: Boolean
    val isUsbOn: Boolean

    /** The tile counts as on only when both settings are on. */
    val isFullyOn: Boolean get() = isDevOn && isUsbOn

    /** Throws SecurityException if the permission is missing or the phone maker blocks the change. */
    fun set(on: Boolean)

    /** Calls [listener] on the main thread whenever a setting changes, until the result is closed. */
    fun watch(listener: () -> Unit): AutoCloseable
}
