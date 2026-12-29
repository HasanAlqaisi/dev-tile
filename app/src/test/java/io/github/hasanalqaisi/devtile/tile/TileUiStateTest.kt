package io.github.hasanalqaisi.devtile.tile

import io.github.hasanalqaisi.devtile.FakeDevSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class TileUiStateTest {
    @Test
    fun `asks for setup when the permission is missing`() {
        val settings = FakeDevSettings(hasPermission = false, isDevOn = true, isUsbOn = true)
        assertEquals("Tap to set up", TileUiState.from(settings).subtitle)
    }

    @Test
    fun `is active only when both settings are on`() {
        assertEquals(TileUiState(true, "On"), TileUiState.from(FakeDevSettings(isDevOn = true, isUsbOn = true)))
        assertEquals(
            TileUiState(false, "USB debugging off"),
            TileUiState.from(FakeDevSettings(isDevOn = true, isUsbOn = false)),
        )
        assertEquals(TileUiState(false, "Off"), TileUiState.from(FakeDevSettings(isDevOn = false, isUsbOn = true)))
        assertEquals(TileUiState(false, "Off"), TileUiState.from(FakeDevSettings()))
    }
}
