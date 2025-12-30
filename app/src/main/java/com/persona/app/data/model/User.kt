package com.persona.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 用户数据模型
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val username: String,
    val displayName: String,
    val avatar: String = "👤",
    val email: String? = null,
    val passwordHash: String? = null,  // 本地存储的密码哈希（简单实现）
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis(),
    val isGuest: Boolean = true,
    val syncEnabled: Boolean = false  // 是否启用云同步
)
