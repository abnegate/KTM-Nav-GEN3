package com.navigator.app.ble

import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DashDiscoveryTest {
    private val dash = DashDiscovery("AA:BB:CC:DD:EE:FF")

    @Test
    fun unnamedDashWithNavigationServiceIsRecognised() {
        val discovered =
            dash.withAdvertisement(
                rssi = -55,
                deviceName = null,
                advertisedName = null,
                services = listOf(BccuProtocol.MAIN_SERVICE),
            )

        assertTrue(discovered.isLikelyDash(savedAddress = null))
        assertNull(discovered.displayName)
    }

    @Test
    fun unrelatedDevicesStayInNearbyResults() {
        val discovered =
            dash.withAdvertisement(
                rssi = -55,
                deviceName = "Enduro headphones",
                advertisedName = null,
                services =
                    listOf(
                        BccuProtocol.PRPC_SERVICE,
                        UUID.fromString("00000700-0000-1000-8000-00805f9b34fb"),
                    ),
            )

        assertFalse(discovered.isLikelyDash("11:22:33:44:55:66"))
    }

    @Test
    fun knownNamesAndSavedAddressWorkWithoutServiceAdvertisement() {
        assertTrue(dash.isLikelyDash(dash.address.lowercase()))
        assertTrue(dash.copy(deviceName = "ktm 1234").isLikelyDash(savedAddress = null))
        assertTrue(dash.copy(deviceName = "HQV 1234", advertisedName = "Dash").isLikelyDash(savedAddress = null))
        assertTrue(dash.copy(advertisedName = "Husqvarna 1234").isLikelyDash(savedAddress = null))
    }

    @Test
    fun scanNameDisplaysWhileAndroidNameIsKeptForReconnect() {
        val discovered =
            dash.withAdvertisement(
                rssi = -55,
                deviceName = "KTM1234",
                advertisedName = "390 Enduro R",
                services = emptyList(),
            )

        assertEquals("390 Enduro R", discovered.displayName)
        assertEquals("KTM1234", discovered.reconnectName)
        assertEquals("390 Enduro R", discovered.copy(deviceName = null).reconnectName)
    }

    @Test
    fun sparseResultsRetainNamesAndNavigationService() {
        val discovered =
            dash
                .withAdvertisement(
                    rssi = -55,
                    deviceName = "Dash",
                    advertisedName = "390 Enduro R",
                    services = listOf(BccuProtocol.MAIN_SERVICE),
                ).withAdvertisement(
                    rssi = -65,
                    deviceName = null,
                    advertisedName = "  ",
                    services = emptyList(),
                )

        assertTrue(discovered.isLikelyDash(savedAddress = null))
        assertEquals("390 Enduro R", discovered.displayName)
        assertEquals("Dash", discovered.reconnectName)
        assertEquals(-65, discovered.rssi)
    }
}
