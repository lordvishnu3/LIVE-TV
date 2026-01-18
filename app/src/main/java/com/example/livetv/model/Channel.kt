package com.example.livetv.model

data class Channel(
    val title: String,
    val url: String,
    val group: String? = null,
    val logo: String? = null
)
