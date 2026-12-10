package com.navigator.app.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * In-memory routing metadata for the Developer screen's notification audit.
 */
object NotificationAudit {

    enum class Verdict {
        /** Turn-by-turn guidance - drove the dash center view. */
        NAV,
        /** Mirrored to the dash's bottom banner. */
        MIRRORED,
        /** Kept for the in-app feed only (mirroring toggled off). */
        CAPTURED,

        /** The listener skipped this notification. */
        SKIPPED,
    }

    enum class Decision(
        val verdict: Verdict,
        val description: String,
    ) {
        EMPTY(Verdict.SKIPPED, "Empty title and text"),
        GUIDANCE(Verdict.NAV, "Turn-by-turn guidance routed to dash center view"),
        APP_EXCLUDED(Verdict.SKIPPED, "App outside the mirrored-apps list"),
        GROUP_SUMMARY(Verdict.SKIPPED, "Group-summary notification"),
        GROUP_CONVERSATION(Verdict.SKIPPED, "Group conversation"),
        WHATSAPP_GROUP(Verdict.SKIPPED, "WhatsApp group conversation"),
        DASH_BANNER(Verdict.MIRRORED, "Routed to dash banner"),
        IN_APP_FEED(Verdict.CAPTURED, "Mirroring is off. Shown in the notification feed"),
        DEVELOPER_TEST(Verdict.MIRRORED, "Injected from Developer settings"),
    }

    data class Event(
        val timeMs: Long,
        val packageName: String,
        val decision: Decision,
    ) {
        val verdict: Verdict get() = decision.verdict
    }

    private const val MAX_EVENTS = 200

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    /**
     * Newest first. A nav app reposts its notification every second or two for
     * the whole ride, so a NAV event from the same package REPLACES the
     * previous head entry instead of prepending - the audit shows "latest
     * guidance from Maps", not two hundred copies of it.
     */
    fun record(event: Event) {
        val current = _events.value
        val head = current.firstOrNull()
        _events.value =
            if (event.verdict == Verdict.NAV && head?.verdict == Verdict.NAV &&
                head.packageName == event.packageName
            ) {
                listOf(event) + current.drop(1)
            } else {
                (listOf(event) + current).take(MAX_EVENTS)
            }
    }

    fun clear() {
        _events.value = emptyList()
    }
}
