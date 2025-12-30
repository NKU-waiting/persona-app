package com.persona.app.data.service

import com.persona.app.data.model.Persona
import com.persona.app.data.service.ai.AIConfig
import com.persona.app.data.service.ai.AIConfigBuilder
import com.persona.app.data.service.ai.AIServiceFactory
import com.persona.app.data.service.ai.AIServiceManager
import com.persona.app.data.service.ai.ChatMessage
import kotlinx.coroutines.flow.Flow

/**
 * AI 服务对象
 * 提供统一的 AI 功能接口，兼容旧代码
 * 
 * 使用方法：
 * 1. 默认使用 Mock 数据（无需配置）
 * 2. 配置真实 AI 服务：AIService.configure(config)
 */
object AIService {
    
    // AI 服务管理器实例
    private var serviceManager: AIServiceManager = AIServiceFactory.create(AIConfigBuilder.mock())
    
    /**
     * 配置 AI 服务
     * @param config AI 配置
     * 
     * 示例：
     * ```
     * // 使用 OpenAI
     * AIService.configure(AIConfigBuilder.openAI(
     *     apiKey = "your-api-key",
     *     model = "gpt-3.5-turbo"
     * ))
     * 
     * // 使用通义千问
     * AIService.configure(AIConfigBuilder.qwen(
     *     apiKey = "your-api-key",
     *     model = "qwen-turbo"
     * ))
     * 
     * // 使用 Mock 数据
     * AIService.configure(AIConfigBuilder.mock())
     * ```
     */
    fun configure(config: AIConfig) {
        serviceManager = AIServiceFactory.create(config)
    }
    
    /**
     * 生成随机 Persona
     * @param userPrompt 可选的用户提示
     * @return PersonaData
     */
    suspend fun generateRandomPersona(
        userPrompt: String? = null
    ): PersonaData {
        val result = serviceManager.generatePersona(
            category = null,
            userPrompt = userPrompt
        )
        
        return PersonaData(
            name = result.name,
            avatar = result.avatar,
            personality = result.personality,
            backstory = result.backstory,
            interests = result.interests
        )
    }
    
    /**
     * 生成动态内容
     * @param persona Persona 实体
     * @return 生成的动态文本
     */
    suspend fun generatePostContent(persona: Persona): String {
        return serviceManager.generatePostContent(persona)
    }
    
    /**
     * 与 Persona 对话
     * @param persona Persona 实体
     * @param message 用户消息
     * @param conversationHistory 对话历史（可选）
     * @return AI 回复
     */
    suspend fun chatWithPersona(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): String {
        android.util.Log.d("AIService", "调用 chatWithPersona")
        val result = serviceManager.generateChatResponse(persona, message, conversationHistory)
        android.util.Log.d("AIService", "获取到回复，长度: ${result.length}")
        return result
    }
    
    /**
     * 流式输出对话（用于打字机效果）
     * @param persona Persona 实体
     * @param message 用户消息
     * @param conversationHistory 对话历史（可选）
     * @return Flow<String> 流式输出的文本
     */
    fun streamChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): Flow<String> {
        return serviceManager.streamChatResponse(persona, message, conversationHistory)
    }
    
    /**
     * 流式输出对话（回调方式，兼容旧代码）
     * @param persona Persona 实体
     * @param message 用户消息
     * @param onChunk 每次接收到新内容时的回调
     */
    suspend fun streamChatResponse(
        persona: Persona,
        message: String,
        onChunk: (String) -> Unit
    ) {
        serviceManager.streamChatResponse(persona, message).collect { chunk ->
            onChunk(chunk)
        }
    }
}

/**
 * Persona 数据类（兼容旧代码）
 */
data class PersonaData(
    val name: String,
    val avatar: String,
    val personality: List<String>,
    val backstory: String,
    val interests: List<String>
)
