package com.navigator.app.controller

import org.junit.Assert.assertSame
import org.junit.Test

class RemoteModeTest {
    @Test
    fun removedModeReturnsControlToTheBike() {
        assertSame(RemoteMode.OFF, RemoteMode.fromId("intercom"))
        assertSame(RemoteMode.OFF, RemoteMode.fromId("unknown"))
        assertSame(RemoteMode.OFF, RemoteMode.fromId(null))
    }

    @Test
    fun currentAndLegacyModesKeepTheirMeaning() {
        RemoteMode.entries.forEach { mode ->
            assertSame(mode, RemoteMode.fromId(mode.id))
        }
        assertSame(RemoteMode.CONTROLLER, RemoteMode.fromId("gamepad"))
        assertSame(RemoteMode.CONTROLLER, RemoteMode.fromId("dash"))
        assertSame(RemoteMode.MUSIC, RemoteMode.fromId("media"))
    }
}
