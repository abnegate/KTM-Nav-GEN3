package com.navigator.app.controller

enum class RemoteMode(
    val id: String,
    val label: String,
) {
    CONTROLLER("controller", "Controller"),
    MUSIC("music", "Music"),
    OFF("off", "Bike (off)"),
    ;

    internal fun needsAccessibilitySetup(isEnabled: () -> Boolean): Boolean = this == CONTROLLER && !isEnabled()

    companion object {
        fun fromId(id: String?): RemoteMode =
            when (id) {
                "controller", "gamepad", "dash" -> CONTROLLER
                "music", "media" -> MUSIC
                else -> OFF
            }
    }
}
