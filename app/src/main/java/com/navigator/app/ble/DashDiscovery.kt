package com.navigator.app.ble

import java.util.UUID

/** Pairing hints retained for one address during a scan. */
internal data class DashDiscovery(
    val address: String,
    val rssi: Int = 0,
    private val deviceName: String? = null,
    private val advertisedName: String? = null,
    private val advertisesNavigation: Boolean = false,
) {
    val displayName: String? get() = advertisedName ?: deviceName

    // Classic Bluetooth reconnect events match against the Android device name.
    val reconnectName: String? get() = deviceName ?: advertisedName

    fun isLikelyDash(savedAddress: String?): Boolean =
        address.equals(savedAddress, ignoreCase = true) ||
            advertisesNavigation ||
            brands.any { brand ->
                deviceName?.contains(brand, ignoreCase = true) == true ||
                    advertisedName?.contains(brand, ignoreCase = true) == true
            }

    fun withAdvertisement(
        rssi: Int,
        deviceName: String?,
        advertisedName: String?,
        services: List<UUID>,
    ): DashDiscovery =
        copy(
            rssi = rssi,
            deviceName = deviceName?.takeUnless(String::isBlank) ?: this.deviceName,
            advertisedName = advertisedName?.takeUnless(String::isBlank) ?: this.advertisedName,
            advertisesNavigation = advertisesNavigation || BccuProtocol.MAIN_SERVICE in services,
        )

    private companion object {
        val brands: List<String> = listOf("KTM", "HQV", "Husqvarna")
    }
}
