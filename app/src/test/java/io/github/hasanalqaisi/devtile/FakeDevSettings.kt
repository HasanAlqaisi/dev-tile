package io.github.hasanalqaisi.devtile

import io.github.hasanalqaisi.devtile.data.DevSettingsRepository

class FakeDevSettings(
    override var hasPermission: Boolean = true,
    override var isDevOn: Boolean = false,
    override var isUsbOn: Boolean = false,
) : DevSettingsRepository {
    override fun set(on: Boolean) {
        isDevOn = on
        isUsbOn = on
    }

    override fun watch(listener: () -> Unit) = AutoCloseable {}
}
