package com.navigator.app.controller

import com.navigator.app.ble.BccuProtocol.HandlebarButton
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteModePickerTest {
    @Test
    fun earlyReleasesReachTheFirstCollectorInOrderOnce() {
        val picker = RemoteModePicker()
        picker.show()
        val session = requireNotNull(picker.session.value)
        picker.show()
        assertSame(session, picker.session.value)

        assertTrue(picker.routeRelease(HandlebarButton.DOWN, pressOwner = null, pickerAtRelease = session))
        assertTrue(picker.routeRelease(HandlebarButton.SET, pressOwner = session, pickerAtRelease = session))

        assertSame(HandlebarButton.DOWN, session.buttons.tryReceive().getOrThrow())
        assertSame(HandlebarButton.SET, session.buttons.tryReceive().getOrThrow())
        assertTrue(session.buttons.tryReceive().isFailure)
    }

    @Test
    fun dismissingDiscardsQueuedAndHeldButtonsWithoutRetargetingThem() {
        val picker = RemoteModePicker()
        picker.show()
        val original = requireNotNull(picker.session.value)
        assertTrue(picker.routeRelease(HandlebarButton.DOWN, pressOwner = original, pickerAtRelease = original))
        assertTrue(picker.dismiss(original))
        assertTrue(original.buttons.tryReceive().isClosed)
        assertTrue(picker.routeRelease(HandlebarButton.UP, pressOwner = original, pickerAtRelease = null))

        picker.show()
        val reopened = requireNotNull(picker.session.value)
        assertNotSame(original, reopened)
        assertFalse(picker.dismiss(original))
        assertTrue(picker.routeRelease(HandlebarButton.UP, pressOwner = original, pickerAtRelease = reopened))
        assertTrue(picker.routeRelease(HandlebarButton.SET, pressOwner = null, pickerAtRelease = original))

        assertSame(reopened, picker.session.value)
        assertTrue(reopened.buttons.tryReceive().isFailure)
    }

    @Test
    fun buttonsWithNoOwnerAtEitherEdgeRemainNormalGestures() {
        val picker = RemoteModePicker()
        picker.show()
        val session = requireNotNull(picker.session.value)
        assertFalse(picker.routeRelease(HandlebarButton.DOWN, pressOwner = null, pickerAtRelease = null))
        assertTrue(session.buttons.tryReceive().isFailure)
    }
}
