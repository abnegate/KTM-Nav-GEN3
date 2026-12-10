package com.navigator.app.audio

import android.Manifest
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class AudioPermissionsTest {
    @Test
    fun appDeclaresAudioSettingsPermission() {
        val androidNamespace = "http://schemas.android.com/apk/res/android"
        val manifest =
            DocumentBuilderFactory
                .newInstance()
                .apply { isNamespaceAware = true }
                .newDocumentBuilder()
                .parse(File("src/main/AndroidManifest.xml"))
        val permissions = manifest.documentElement.getElementsByTagName("uses-permission")

        assertTrue(
            "Navigator must declare its own audio settings permission",
            (0 until permissions.length).any { index ->
                val permission = permissions.item(index) as Element
                permission.getAttributeNS(androidNamespace, "name") == Manifest.permission.MODIFY_AUDIO_SETTINGS &&
                    !permission.hasAttributeNS(androidNamespace, "maxSdkVersion")
            },
        )
    }
}
