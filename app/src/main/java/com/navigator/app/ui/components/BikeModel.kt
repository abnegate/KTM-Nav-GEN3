package com.navigator.app.ui.components

/** KTM model selected for the home card. Dash compatibility is detected during pairing. */
enum class BikeModel(
    val id: String,
    val label: String,
) {
    DUKE("duke", "Duke"),
    ADVENTURE("adventure", "Adventure"),
    ENDURO("enduro", "Enduro R"),
    ;

    companion object {
        fun fromId(id: String?): BikeModel = entries.firstOrNull { it.id == id } ?: ADVENTURE
    }
}
