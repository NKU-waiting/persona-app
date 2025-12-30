package com.persona.app.data.service.ai

/**
 * AI 配置类
 * 管理 AI 服务的配置信息
 */
data class AIConfig(
    val provider: AIProviderType = AIProviderType.MOCK,
    val apiKey: String = "",
    val model: String = "",
    val baseUrl: String = ""
)

/**
 * AI 提供商类型
 */
enum class AIProviderType {
    OPENAI,      // OpenAI GPT
    QWEN,        // 阿里云通义千问
    MOCK         // Mock 数据（用于测试）
}

/**
 * AI 配置构建器
 */
object AIConfigBuilder {
    
    /**
     * 创建 OpenAI 配置
     * @param apiKey OpenAI API Key
     * @param model 模型名称，默认 gpt-3.5-turbo
     * @param baseUrl API 基础 URL，默认官方地址
     */
    fun openAI(
        apiKey: String,
        model: String = "gpt-3.5-turbo",
        baseUrl: String = "https://api.openai.com/v1"
    ) = AIConfig(
        provider = AIProviderType.OPENAI,
        apiKey = apiKey,
        model = model,
        baseUrl = baseUrl
    )
    
    /**
     * 创建通义千问配置
     * @param apiKey 阿里云 API Key
     * @param model 模型名称，默认 qwen-turbo
     * @param baseUrl API 基础 URL，默认官方地址
     */
    fun qwen(
        apiKey: String,
        model: String = "qwen-turbo",
        baseUrl: String = "https://dashscope.aliyuncs.com/api/v1"
    ) = AIConfig(
        provider = AIProviderType.QWEN,
        apiKey = apiKey,
        model = model,
        baseUrl = baseUrl
    )
    
    /**
     * 创建 Mock 配置（用于测试）
     */
    fun mock() = AIConfig(
        provider = AIProviderType.MOCK
    )
}

/**
 * AI 服务工厂
 * 根据配置创建对应的 AI 服务
 */
object AIServiceFactory {
    
    /**
     * 创建 AI 服务管理器
     * @param config AI 配置
     * @return AI 服务管理器实例
     */
    fun create(config: AIConfig): AIServiceManager {
        return when (config.provider) {
            AIProviderType.OPENAI -> {
                val provider = OpenAIProvider(
                    apiKey = config.apiKey,
                    model = config.model,
                    baseUrl = config.baseUrl
                )
                AIServiceManager(provider, enableMock = false)
            }
            
            AIProviderType.QWEN -> {
                val provider = QwenProvider(
                    apiKey = config.apiKey,
                    model = config.model,
                    baseUrl = config.baseUrl
                )
                AIServiceManager(provider, enableMock = false)
            }
            
            AIProviderType.MOCK -> {
                // Mock 模式不需要真实的 Provider
                AIServiceManager(
                    provider = object : AIProvider {
                        override suspend fun generateChatResponse(
                            persona: com.persona.app.data.model.Persona,
                            message: String,
                            conversationHistory: List<ChatMessage>
                        ): String = ""
                        
                        override suspend fun streamChatResponse(
                            persona: com.persona.app.data.model.Persona,
                            message: String,
                            conversationHistory: List<ChatMessage>,
                            onChunk: (String) -> Unit
                        ) {}
                        
                        override suspend fun generatePostContent(
                            persona: com.persona.app.data.model.Persona
                        ): String = ""
                        
                        override suspend fun generatePersona(
                            category: String?,
                            userPrompt: String?
                        ): PersonaGenerationResult = PersonaGenerationResult(
                            name = "",
                            avatar = "",
                            personality = emptyList(),
                            backstory = "",
                            interests = emptyList()
                        )
                    },
                    enableMock = true
                )
            }
        }
    }
}
