package com.navigator.app.notifications

import androidx.collection.LruCache

/** Live guidance supplies images continuously, so bound retained allocations to one MiB. */
internal class CalibrationCandidates<Image : Any>(
    private val bytes: (Image) -> Int,
) : LruCache<Int, Image>(MEMORY_BUDGET) {
    override fun sizeOf(
        key: Int,
        value: Image,
    ): Int = bytes(value)

    private companion object {
        const val MEMORY_BUDGET = 1024 * 1024
    }
}
