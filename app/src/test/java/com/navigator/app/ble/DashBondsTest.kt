package com.navigator.app.ble

import org.junit.Assert.assertEquals
import org.junit.Test

class DashBondsTest {
    @Test
    fun unavailableBondListProducesNoPairingCandidates() {
        assertEquals(emptyList<DashDiscovery>(), DashBonds.discover(null).toList())
    }
}
