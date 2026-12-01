package com.example.panalsuite.model

/** A public holiday from the external API. date uses the ISO format yyyy-MM-dd. */
data class Holiday(
    val date: String,
    val name: String
)
