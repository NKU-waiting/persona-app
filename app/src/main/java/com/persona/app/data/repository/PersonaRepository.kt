package com.persona.app.data.repository

import com.persona.app.data.local.PersonaDao
import com.persona.app.data.model.Message
import com.persona.app.data.model.Persona
import com.persona.app.data.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PersonaRepository(
    private val personaDao: PersonaDao,
    private val sharedPersonaDao: PersonaDao? = null
) {

    // Persona operations
    fun getAllPersonas(): Flow<List<Persona>> {
        // 只从共享数据库获取，避免重复
        return if (sharedPersonaDao != null) {
            android.util.Log.d("PersonaRepository", "从共享数据库获取 Persona")
            sharedPersonaDao.getAllPersonas().map { personas ->
                android.util.Log.d("PersonaRepository", "共享数据库返回 ${personas.size} 个 Persona")
                personas
            }
        } else {
            android.util.Log.d("PersonaRepository", "从用户数据库获取 Persona")
            personaDao.getAllPersonas()
        }
    }

    suspend fun getPersonaById(personaId: String): Persona? {
        // 先从用户数据库查找，再从共享数据库查找
        return personaDao.getPersonaById(personaId) 
            ?: sharedPersonaDao?.getPersonaById(personaId)
    }

    suspend fun getMyPersona(): Persona? = personaDao.getMyPersona()

    suspend fun createPersona(persona: Persona) {
        val personaWithId = persona.copy(id = UUID.randomUUID().toString())
        
        // 只保存到共享数据库，让所有用户都能看到
        if (sharedPersonaDao != null) {
            try {
                sharedPersonaDao.insertPersona(personaWithId)
                android.util.Log.d("PersonaRepository", "Persona 已保存到共享数据库: ${personaWithId.name}")
            } catch (e: Exception) {
                android.util.Log.e("PersonaRepository", "保存到共享数据库失败", e)
                // 如果共享数据库失败，保存到用户数据库作为备份
                personaDao.insertPersona(personaWithId)
            }
        } else {
            // 如果没有共享数据库，保存到用户数据库
            personaDao.insertPersona(personaWithId)
        }
    }

    suspend fun updatePersona(persona: Persona) {
        personaDao.updatePersona(persona)
    }

    suspend fun deletePersona(persona: Persona) {
        personaDao.deletePersona(persona)
    }

    // Post operations
    fun getAllPosts(): Flow<List<Post>> {
        // 只从共享数据库获取，避免重复
        return if (sharedPersonaDao != null) {
            sharedPersonaDao.getAllPosts().map { posts ->
                android.util.Log.d("PersonaRepository", "共享数据库返回 ${posts.size} 个 Post")
                posts.sortedByDescending { it.createdAt }
            }
        } else {
            personaDao.getAllPosts()
        }
    }

    fun getPostsByPersona(personaId: String): Flow<List<Post>> {
        // 只从共享数据库获取
        return if (sharedPersonaDao != null) {
            sharedPersonaDao.getPostsByPersona(personaId).map { posts ->
                posts.sortedByDescending { it.createdAt }
            }
        } else {
            personaDao.getPostsByPersona(personaId)
        }
    }

    suspend fun createPost(post: Post) {
        val postWithId = post.copy(id = UUID.randomUUID().toString())
        
        // 保存到共享数据库，让所有用户都能看到
        if (sharedPersonaDao != null) {
            try {
                sharedPersonaDao.insertPost(postWithId)
                android.util.Log.d("PersonaRepository", "Post 已保存到共享数据库")
            } catch (e: Exception) {
                android.util.Log.e("PersonaRepository", "保存 Post 到共享数据库失败", e)
                // 如果共享数据库失败，保存到用户数据库作为备份
                personaDao.insertPost(postWithId)
            }
        } else {
            // 如果没有共享数据库，保存到用户数据库
            personaDao.insertPost(postWithId)
        }
    }

    suspend fun likePost(post: Post) {
        personaDao.updatePost(post.copy(likes = post.likes + 1))
    }

    // Message operations
    fun getMessagesByPersona(personaId: String): Flow<List<Message>> = 
        personaDao.getMessagesByPersona(personaId)

    suspend fun sendMessage(message: Message) {
        val finalMessage = if (message.id.isEmpty()) {
            message.copy(id = UUID.randomUUID().toString())
        } else {
            message
        }
        android.util.Log.d("PersonaRepository", "插入消息: ID=${finalMessage.id}, type=${finalMessage.messageType}, mediaUrl=${finalMessage.mediaUrl}")
        personaDao.insertMessage(finalMessage)
        android.util.Log.d("PersonaRepository", "消息插入完成")
    }

    suspend fun clearMessages(personaId: String) {
        personaDao.deleteMessagesByPersona(personaId)
    }
}
