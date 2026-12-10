package com.navigator.app.controller

import com.navigator.app.ble.BccuProtocol.HandlebarButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ControllerStateMachineTest {
    @Test
    fun homeTilesReachTheirCorrespondingScreensAndActions() {
        val actions = RecordingActions()
        val controller = ControllerStateMachine(actions)

        controller.touchSelectGrid(0, 0)
        assertSame(ControllerScreen.NOTIFICATIONS, controller.screen)
        controller.touchSelectGrid(1, 0)
        assertSame(ControllerScreen.DIRECTION, controller.screen)
        controller.touchSelectGrid(2, 0)
        assertSame(ControllerScreen.MUSIC, controller.screen)
        (3..6).forEach { controller.touchSelectGrid(it, 0) }

        assertEquals(listOf(HomeTile.RIDES, HomeTile.REMOTE, HomeTile.HOME, HomeTile.EXIT), actions.selected)
    }

    @Test
    fun handlebarSelectionWrapsFromFirstTileToExit() {
        val actions = RecordingActions()
        val controller = ControllerStateMachine(actions)

        controller.onButton(HandlebarButton.BACK, 0)
        controller.onButton(HandlebarButton.UP, 0)
        controller.onButton(HandlebarButton.SET, 0)

        assertEquals(listOf(HomeTile.EXIT), actions.selected)
    }

    private class RecordingActions : ControllerStateMachine.Actions {
        val selected: MutableList<HomeTile> = mutableListOf()

        override fun playPauseMedia() = Unit

        override fun nextTrack() = Unit

        override fun previousTrack() = Unit

        override fun answerCall() = Unit

        override fun rejectCall() = Unit

        override fun minimizeToHome() {
            selected.add(HomeTile.HOME)
        }

        override fun openMaps() = Unit

        override fun showWatchdogWarning() = Unit

        override fun openRides() {
            selected.add(HomeTile.RIDES)
        }

        override fun exitApp() {
            selected.add(HomeTile.EXIT)
        }

        override fun showRemoteModePicker() {
            selected.add(HomeTile.REMOTE)
        }
    }
}
