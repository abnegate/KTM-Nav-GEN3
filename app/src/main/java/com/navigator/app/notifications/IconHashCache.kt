package com.navigator.app.notifications

import android.content.Context
import android.graphics.Bitmap
import com.navigator.app.ble.BccuProtocol
import com.navigator.app.logging.AppLogger
import com.navigator.app.settings.AppSettings

/**
 * Lookup for rider-approved maneuver assignments. Candidate images live in memory.
 */
object IconHashCache {
    private val candidates = CalibrationCandidates<Bitmap> { it.allocationByteCount }

    fun lookup(
        hash: Int,
        context: Context,
    ): BccuProtocol.TurnIcon? {
        AppSettings(context).getTurnCalibration(hash)?.let { name ->
            val icon = BccuProtocol.TurnIcon.entries.firstOrNull { it.name == name }
            if (icon != null) {
                AppLogger.log("IconCache", "Calibrated glyph match -> ${icon.name}")
                return icon
            }
        }
        return null
    }

    fun recentCandidates(): List<Pair<Int, Bitmap>> = candidates.snapshot().toList().asReversed()

    fun hashBitmap(bitmap: Bitmap): Int {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return pixels.contentHashCode()
    }

    fun rememberCandidate(
        hash: Int,
        bitmap: Bitmap,
    ) {
        if (candidates[hash] == null) candidates.put(hash, bitmap)
    }
}
