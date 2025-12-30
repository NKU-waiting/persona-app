package com.persona.app.data.local

import androidx.room.*
import com.persona.app.data.model.Message
import com.persona.app.data.model.Persona
import com.persona.app.data.model.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonaDao {
    // Persona operations
    @Query("SELECT * FROM personas")
    fun getAllPersonas(): Flow<List<Persona>>

    @Query("SELECT * FROM personas WHERE id = :personaId")
    suspend fun getPersonaById(personaId: String): Persona?

    @Query("SELECT * FROM personas WHERE isMyPersona = 1 LIMIT 1")
    suspend fun getMyPersona(): Persona?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersona(persona: Persona)

    @Update
    suspend fun updatePersona(persona: Persona)

    @Delete
    suspend fun deletePersona(persona: Persona)

    // Post operations
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE personaId = :personaId ORDER BY createdAt DESC")
    fun getPostsByPersona(personaId: String): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)

    @Update
    suspend fun updatePost(post: Post)

    @Delete
    suspend fun deletePost(post: Post)

    // Message operations
    @Query("SELECT * FROM messages WHERE (senderId = :personaId OR receiverId = :personaId) ORDER BY timestamp ASC")
    fun getMessagesByPersona(personaId: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("DELETE FROM messages WHERE senderId = :personaId OR receiverId = :personaId")
    suspend fun deleteMessagesByPersona(personaId: String)
}
