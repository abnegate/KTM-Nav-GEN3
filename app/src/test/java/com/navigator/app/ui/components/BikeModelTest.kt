package com.navigator.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class BikeModelTest {
    @Test
    fun enduroUsesItsOwnPersistedId() {
        assertEquals("enduro", BikeModel.ENDURO.id)
        assertSame(BikeModel.ENDURO, BikeModel.fromId("enduro"))
    }

    @Test
    fun existingIdsStillResolve() {
        assertSame(BikeModel.DUKE, BikeModel.fromId("duke"))
        assertSame(BikeModel.ADVENTURE, BikeModel.fromId("adventure"))
    }

    @Test
    fun missingOrUnknownIdUsesAdventure() {
        assertSame(BikeModel.ADVENTURE, BikeModel.fromId(null))
        assertSame(BikeModel.ADVENTURE, BikeModel.fromId("unknown"))
    }
}
