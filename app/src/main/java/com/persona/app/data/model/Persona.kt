package com.persona.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.persona.app.data.local.Converters

@Entity(tableName = "personas")
@TypeConverters(Converters::class)
data class Persona(
    @PrimaryKey
    val id: String,
    val name: String,
    val avatar: String,
    val personality: List<String>,
    val backstory: String,
    val interests: List<String>,
    val greeting: String = "你好！很高兴认识你！",  // 开场白
    val createdAt: Long = System.currentTimeMillis(),
    val userId: String = "default_user",
    val isMyPersona: Boolean = false
)

enum class PersonalityTrait {
    FRIENDLY,
    SERIOUS,
    HUMOROUS,
    CREATIVE,
    ANALYTICAL,
    ADVENTUROUS
}
