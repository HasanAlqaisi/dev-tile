package io.github.hasanalqaisi.devtile.setup

import io.github.hasanalqaisi.devtile.FakeDevSettings
import io.github.hasanalqaisi.devtile.data.DeveloperPageChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SetupViewModelTest {
    private val settings = FakeDevSettings(isDevOn = true, isUsbOn = true)
    private var pageReady = true
    private var pageChecks = 0
    private val page = DeveloperPageChecker { pageChecks++; pageReady }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(canAddTileFromApp: Boolean = true) =
        SetupViewModel(settings, page, canAddTileFromApp)

    private fun TestScope.eventsOf(viewModel: SetupViewModel): List<SetupEvent> {
        val events = mutableListOf<SetupEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }

    @Test
    fun `shows the grant steps until the permission is given`() {
        settings.hasPermission = false
        val state = viewModel().state.value
        assertTrue(state.showGrantSteps)
        assertFalse(state.showAddTileButton)
        assertFalse(state.showManualTileHint)
    }

    @Test
    fun `offers the add button where Android supports it`() {
        val state = viewModel(canAddTileFromApp = true).state.value
        assertFalse(state.showGrantSteps)
        assertTrue(state.showAddTileButton)
        assertFalse(state.showManualTileHint)
    }

    @Test
    fun `explains the manual way on older Android`() {
        val state = viewModel(canAddTileFromApp = false).state.value
        assertFalse(state.showAddTileButton)
        assertTrue(state.showManualTileHint)
    }

    @Test
    fun `refresh notices a newly granted permission`() {
        settings.hasPermission = false
        val viewModel = viewModel()
        settings.hasPermission = true
        viewModel.refresh()
        assertTrue(viewModel.state.value.ready)
    }

    @Test
    fun `long-press does nothing without the permission`() = runTest {
        settings.hasPermission = false
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        viewModel.onTileLongPressed()
        advanceUntilIdle()
        assertEquals(emptyList<SetupEvent>(), events)
    }

    @Test
    fun `long-press does nothing while developer options are off`() = runTest {
        settings.isDevOn = false
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        viewModel.onTileLongPressed()
        advanceUntilIdle()
        assertEquals(emptyList<SetupEvent>(), events)
    }

    @Test
    fun `long-press opens the developer page when it is ready`() = runTest {
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        viewModel.onTileLongPressed()
        advanceUntilIdle()
        assertEquals(listOf<SetupEvent>(SetupEvent.OpenDeveloperPage), events)
    }

    @Test
    fun `long-press waits for the developer page to become ready`() = runTest {
        pageReady = false
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        viewModel.onTileLongPressed()
        advanceTimeBy(250)
        assertEquals(listOf<SetupEvent>(SetupEvent.ShowRefreshPage), events)

        pageReady = true
        advanceUntilIdle()
        assertEquals(listOf(SetupEvent.ShowRefreshPage, SetupEvent.OpenDeveloperPage), events)
    }

    @Test
    fun `long-press gives up when the developer page never becomes ready`() = runTest {
        pageReady = false
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        viewModel.onTileLongPressed()
        advanceUntilIdle()
        assertEquals(listOf<SetupEvent>(SetupEvent.ShowRefreshPage), events)
        assertEquals(1 + SetupViewModel.REFRESH_ATTEMPTS, pageChecks)
    }
}
