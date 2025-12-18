package com.securechat.chatty.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val contactId: Int,
    val content: String,
    val timestamp: Long,
    val isSent: Boolean,
    val isDelivered: Boolean = false
)