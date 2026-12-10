package com.navigator.app.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice

internal object DashBonds {
    @SuppressLint("MissingPermission") // Pairing checks Bluetooth permissions before reading bonds.
    fun discover(devices: Set<BluetoothDevice>?): Sequence<DashDiscovery> =
        devices.orEmpty().asSequence().map { device ->
            DashDiscovery(
                address = device.address,
                deviceName = device.name?.takeUnless(String::isBlank),
            )
        }
}
