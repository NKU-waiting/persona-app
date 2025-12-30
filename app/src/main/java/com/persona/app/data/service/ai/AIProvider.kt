package com.persona.app.data.service.ai

import com.persona.app.data.model.Persona

/**
 * AI 提供商接口
 * 定义所有 AI 服务需要实现的基本功能
 */
interface AIProvider {
    
    /**
     * 生成聊天回复
     * @param persona Persona 实体，包含人设信息
     * @param message 用户消息
     * @param conversationHistory 对话历史（可选）
     * @return AI 生成的回复
     */
    suspend fun generateChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): String
    
    /**
     * 流式生成聊天回复
     * @param persona Persona 实体
     * @param message 用户消息
     * @param conversationHistory 对话历史
     * @param onChunk 每次接收到新内容时的回调
     */
    suspend fun streamChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList(),
        onChunk: (String) -> Unit
    )
    
    /**
     * 生成动态内容
     * @param persona Persona 实体
     * @return 生成的动态文本
     */
    suspend fun generatePostContent(persona: Persona): String
    
    /**
     * 生成 Persona 设定
     * @param category Persona 类别
     * @param userPrompt 用户提示（可选）
     * @return 生成的 Persona 数据
     */
    suspend fun generatePersona(category: String?, userPrompt: String?): PersonaGenerationResult
}

/**
 * 聊天消息数据类
 */
data class ChatMessage(
    val role: String, // "user" 或 "assistant"
    val content: String
)

/**
 * Persona 生成结果
 */
data class PersonaGenerationResult(
    val name: String,
    val avatar: String,
    val personality: List<String>,
    val backstory: String,
    val interests: List<String>
)
