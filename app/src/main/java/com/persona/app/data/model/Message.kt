package com.persona.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageType {
    TEXT,      // 文本消息
    IMAGE,     // 图片消息
    VOICE,     // 语音消息
    MUSIC      // 音乐消息
}

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey
    val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isFromUser: Boolean = true,
    val messageType: String = MessageType.TEXT.name,  // 消息类型
    val mediaUrl: String? = null  // 多媒体 URL（图片、语音、音乐）
)
