package com.example.figma

import com.google.firebase.Timestamp

data class Notification(
    val id: String = "",
    val heading: String = "",
    val info: String = "",
    val data: String = "",
    val timestamp: Timestamp? = null
)