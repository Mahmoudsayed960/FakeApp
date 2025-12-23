package com.example.askanswermlkit

data class Message(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long,
    val suggestions: List<String> = emptyList(),
)
