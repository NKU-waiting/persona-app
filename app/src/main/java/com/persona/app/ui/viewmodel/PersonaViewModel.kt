package com.persona.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.persona.app.data.model.Message
import com.persona.app.data.model.Persona
import com.persona.app.data.model.Post
import com.persona.app.data.repository.PersonaRepository
import com.persona.app.data.service.AIService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PersonaViewModel(private val repository: PersonaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonaUiState())
    val uiState: StateFlow<PersonaUiState> = _uiState.asStateFlow()

    val personas: StateFlow<List<Persona>> = repository.getAllPersonas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val posts: StateFlow<List<Post>> = repository.getAllPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        android.util.Log.d("PersonaViewModel", "ViewModel 初始化: ${this.hashCode()}")
        loadMyPersona()
    }

    private fun loadMyPersona() {
        viewModelScope.launch {
            val myPersona = repository.getMyPersona()
            _uiState.update { it.copy(myPersona = myPersona) }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        android.util.Log.d("PersonaViewModel", "ViewModel 清除: ${this.hashCode()}")
    }

    fun createPersona(
        name: String,
        avatar: String,
        personality: List<String>,
        backstory: String,
        interests: List<String>,
        greeting: String = "你好！很高兴认识你！",
        userId: String = "default_user"
    ) {
        viewModelScope.launch {
            val personaId = java.util.UUID.randomUUID().toString()
            val persona = Persona(
                id = personaId,
                name = name,
                avatar = avatar,
                personality = personality,
                backstory = backstory,
                interests = interests,
                greeting = greeting,
                userId = userId,
                isMyPersona = true
            )
            repository.createPersona(persona)
            
            // 自动发布一条介绍动态
            val introPost = Post(
                id = "",
                personaId = personaId,
                content = "大家好！我是 $name。$backstory",
                likes = 0,
                comments = 0,
                createdAt = System.currentTimeMillis()
            )
            repository.createPost(introPost)
            android.util.Log.d("PersonaViewModel", "已为 $name 创建介绍动态")
        }
    }

    fun generateRandomPersona(
        userPrompt: String? = null,
        onResult: (com.persona.app.data.service.PersonaData) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val personaData = AIService.generateRandomPersona(userPrompt)
                onResult(personaData)
            } catch (e: Exception) {
                // 处理错误
                e.printStackTrace()
            }
        }
    }

    fun createPost(content: String, personaId: String) {
        viewModelScope.launch {
            val post = Post(
                id = "",
                personaId = personaId,
                content = content
            )
            repository.createPost(post)
        }
    }

    fun generatePostContent(persona: Persona) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true) }
            val content = AIService.generatePostContent(persona)
            _uiState.update { it.copy(generatedContent = content, isGenerating = false) }
        }
    }

    fun likePost(post: Post) {
        viewModelScope.launch {
            repository.likePost(post)
        }
    }

    fun loadMessages(personaId: String) {
        viewModelScope.launch {
            repository.getMessagesByPersona(personaId)
                .collect { messages ->
                    _uiState.update { it.copy(messages = messages) }
                }
        }
    }
    
    /**
     * 发送开场白（不触发 AI 回复）
     */
    fun sendGreeting(personaId: String, greeting: String) {
        viewModelScope.launch {
            val message = Message(
                id = java.util.UUID.randomUUID().toString(),
                senderId = personaId,
                receiverId = "user",
                content = greeting,
                isFromUser = false
            )
            repository.sendMessage(message)
        }
    }

    fun sendMessage(personaId: String, content: String, isFromUser: Boolean = true) {
        viewModelScope.launch {
            android.util.Log.d("PersonaViewModel", "发送消息: $content")
            
            val message = Message(
                id = "",
                senderId = if (isFromUser) "user" else personaId,
                receiverId = if (isFromUser) personaId else "user",
                content = content,
                isFromUser = isFromUser
            )
            repository.sendMessage(message)

            // 如果是用户发送的消息，获取 AI 回复
            if (isFromUser) {
                val persona = repository.getPersonaById(personaId)
                if (persona != null) {
                    android.util.Log.d("PersonaViewModel", "开始获取 AI 回复，Persona: ${persona.name}")
                    
                    _uiState.update { it.copy(isTyping = true) }
                    
                    try {
                        // 获取最近的对话历史（最多10轮）
                        val recentMessages = _uiState.value.messages.takeLast(20) // 10轮对话 = 20条消息
                        val conversationHistory = recentMessages.map { msg ->
                            com.persona.app.data.service.ai.ChatMessage(
                                role = if (msg.isFromUser) "user" else "assistant",
                                content = msg.content
                            )
                        }
                        
                        android.util.Log.d("PersonaViewModel", "使用 ${conversationHistory.size} 条历史消息")
                        
                        // 获取 AI 回复（带历史）
                        val reply = AIService.chatWithPersona(persona, content, conversationHistory)
                        
                        android.util.Log.d("PersonaViewModel", "AI 回复完成")
                        
                        // 模拟打字机效果
                        _uiState.update { it.copy(isTyping = false, streamingMessage = "") }
                        
                        for (i in reply.indices) {
                            kotlinx.coroutines.delay(30)
                            _uiState.update { it.copy(streamingMessage = reply.substring(0, i + 1)) }
                        }
                        
                        // 清除流式消息，保存完整回复
                        _uiState.update { it.copy(streamingMessage = null) }
                        
                        val aiMessage = Message(
                            id = "",
                            senderId = personaId,
                            receiverId = "user",
                            content = reply,
                            isFromUser = false
                        )
                        repository.sendMessage(aiMessage)
                        
                    } catch (e: Exception) {
                        android.util.Log.e("PersonaViewModel", "AI 回复失败", e)
                        _uiState.update { it.copy(isTyping = false, streamingMessage = null) }
                        
                        // 发送错误消息
                        val errorMessage = Message(
                            id = "",
                            senderId = personaId,
                            receiverId = "user",
                            content = "抱歉，我现在无法回复。(${e.message})",
                            isFromUser = false
                        )
                        repository.sendMessage(errorMessage)
                    }
                } else {
                    android.util.Log.e("PersonaViewModel", "找不到 Persona: $personaId")
                }
            }
        }
    }

    fun clearGeneratedContent() {
        _uiState.update { it.copy(generatedContent = null) }
    }

    suspend fun getPersonaById(personaId: String): Persona? {
        return repository.getPersonaById(personaId)
    }
    
    /**
     * 获取推荐的 Persona
     */
    suspend fun getRecommendations(
        userId: String,
        count: Int = 10,
        forceRefresh: Boolean = false
    ): List<Persona> {
        return try {
            android.util.Log.d("PersonaViewModel", "获取推荐，用户: $userId")
            
            // 获取用户创建的 Persona
            val myPersonas = repository.getAllPersonas().first()
                .filter { it.isMyPersona && it.userId == userId }
            
            // 创建推荐服务
            val recommendationService = com.persona.app.data.service.RecommendationService(repository)
            
            // 获取推荐
            recommendationService.recommendPersonas(userId, myPersonas, count)
        } catch (e: Exception) {
            android.util.Log.e("PersonaViewModel", "获取推荐失败", e)
            emptyList()
        }
    }
    
    // 扩展函数：获取 Flow 的第一个值
    private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.first(): T {
        var result: T? = null
        var hasValue = false
        
        try {
            this.collect { value ->
                if (!hasValue) {
                    result = value
                    hasValue = true
                    // 取消收集
                    throw CancellationException("Got first value")
                }
            }
        } catch (e: CancellationException) {
            // 正常取消，忽略
        }
        
        return result ?: throw NoSuchElementException("Flow is empty")
    }
    
    private class CancellationException(message: String) : Exception(message)
    
    /**
     * 生成并发送图片消息
     */
    fun generateAndSendImage(personaId: String, prompt: String? = null) {
        viewModelScope.launch {
            val persona = repository.getPersonaById(personaId)
            if (persona != null) {
                android.util.Log.d("PersonaViewModel", "开始生成图片")
                
                _uiState.update { it.copy(isTyping = true) }
                
                try {
                    // 生成图片
                    val imageUrl = com.persona.app.data.service.multimodal.MultimodalService.generateImage(persona, prompt)
                    
                    android.util.Log.d("PersonaViewModel", "图片生成完成: $imageUrl")
                    
                    _uiState.update { it.copy(isTyping = false) }
                    
                    // 保存图片消息
                    val imageMessage = Message(
                        id = java.util.UUID.randomUUID().toString(),
                        senderId = personaId,
                        receiverId = "user",
                        content = prompt ?: "根据我的人设生成的图片",
                        isFromUser = false,
                        messageType = com.persona.app.data.model.MessageType.IMAGE.name,
                        mediaUrl = imageUrl
                    )
                    
                    android.util.Log.d("PersonaViewModel", "保存图片消息: ID=${imageMessage.id}, type=${imageMessage.messageType}, URL=${imageMessage.mediaUrl}")
                    repository.sendMessage(imageMessage)
                    android.util.Log.d("PersonaViewModel", "图片消息已保存到数据库")
                    
                    // 手动触发消息列表更新
                    android.util.Log.d("PersonaViewModel", "当前消息数量: ${_uiState.value.messages.size}")
                    
                } catch (e: Exception) {
                    android.util.Log.e("PersonaViewModel", "图片生成失败", e)
                    _uiState.update { it.copy(isTyping = false) }
                    
                    // 发送错误消息
                    val errorMessage = Message(
                        id = "",
                        senderId = personaId,
                        receiverId = "user",
                        content = "抱歉，图片生成失败。(${e.message})",
                        isFromUser = false
                    )
                    repository.sendMessage(errorMessage)
                }
            }
        }
    }
}

data class PersonaUiState(
    val myPersona: Persona? = null,
    val messages: List<Message> = emptyList(),
    val isTyping: Boolean = false,
    val isGenerating: Boolean = false,
    val generatedContent: String? = null,
    val streamingMessage: String? = null
)
