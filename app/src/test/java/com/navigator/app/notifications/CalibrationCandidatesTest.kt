package com.navigator.app.notifications

import android.content.Context
import android.graphics.Bitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalibrationCandidatesTest {
    @Test
    fun rawBitmapCaptureDoesNotReceiveAnAndroidStorageContext() {
        val captureMethods =
            IconHashCache::class.java.declaredMethods.filter { method ->
                Bitmap::class.java in method.parameterTypes && method.returnType == Void.TYPE
            }

        assertTrue(captureMethods.isNotEmpty())
        assertFalse(captureMethods.any { Context::class.java in it.parameterTypes })
    }

    @Test
    fun candidatesAreEvictedAndNeverReloadedByANewCache() {
        val candidates = CalibrationCandidates<ByteArray> { it.size }
        val first = ByteArray(candidates.maxSize())
        val second = byteArrayOf(1)

        candidates.put(1, first)
        candidates.put(2, second)

        assertEquals(mapOf(2 to second), candidates.snapshot())
        assertTrue(CalibrationCandidates<ByteArray> { it.size }.snapshot().isEmpty())
    }
}
