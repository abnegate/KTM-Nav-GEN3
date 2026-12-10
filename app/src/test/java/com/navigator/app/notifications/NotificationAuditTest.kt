package com.navigator.app.notifications

import java.lang.reflect.Modifier
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationAuditTest {
    @After
    fun clearAudit() {
        NotificationAudit.clear()
    }

    @Test
    fun storedEventsHaveNoFieldsForNotificationContent() {
        val fields =
            NotificationAudit.Event::class.java.declaredFields
                .filterNot { Modifier.isStatic(it.modifiers) }
                .map { it.name }
                .toSet()

        assertEquals(setOf("timeMs", "packageName", "decision"), fields)
    }

    @Test
    fun repeatedGuidanceKeepsTheLatestRoutingMetadata() {
        val skipped = NotificationAudit.Event(1, "com.whatsapp", NotificationAudit.Decision.WHATSAPP_GROUP)
        val guidance = NotificationAudit.Event(2, "com.google.android.apps.maps", NotificationAudit.Decision.GUIDANCE)
        val updated = guidance.copy(timeMs = 3)

        NotificationAudit.record(skipped)
        NotificationAudit.record(guidance)
        NotificationAudit.record(updated)

        assertEquals(listOf(updated, skipped), NotificationAudit.events.value)
        assertEquals(NotificationAudit.Verdict.NAV, updated.verdict)
        assertEquals(NotificationAudit.Verdict.SKIPPED, skipped.verdict)
    }
}
