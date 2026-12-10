package com.navigator.app.controller

import com.navigator.app.ble.BccuProtocol.HandlebarButton
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class RemoteModePicker {
    class Session {
        private val queue = Channel<HandlebarButton>(Channel.UNLIMITED)
        val buttons: ReceiveChannel<HandlebarButton> = queue

        fun enqueue(button: HandlebarButton) {
            queue.trySend(button)
        }

        fun cancel() {
            queue.cancel()
        }
    }

    private val current = MutableStateFlow<Session?>(null)
    val session: StateFlow<Session?> = current.asStateFlow()

    fun show() {
        if (current.value == null) {
            current.compareAndSet(null, Session())
        }
    }

    fun dismiss(session: Session): Boolean {
        if (!current.compareAndSet(session, null)) return false
        session.cancel()
        return true
    }

    /** A picker-owned press remains consumed even if its session has already closed. */
    fun routeRelease(
        button: HandlebarButton,
        pressOwner: Session?,
        pickerAtRelease: Session?,
    ): Boolean {
        val owner = pressOwner ?: pickerAtRelease ?: return false
        if (current.value === owner) owner.enqueue(button)
        return true
    }
}
