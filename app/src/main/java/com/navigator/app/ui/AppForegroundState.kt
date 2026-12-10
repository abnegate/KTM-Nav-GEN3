package com.navigator.app.ui

/** Whether Navigator has a resumed activity for user-facing actions. */
object AppForegroundState {
    @Volatile
    var isForeground: Boolean = false
}
