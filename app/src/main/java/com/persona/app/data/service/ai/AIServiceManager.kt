package com.persona.app.data.service.ai

import com.persona.app.data.model.Persona
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

/**
 * AI 服务管理器
 * 统一管理不同的 AI 提供商，提供统一的调用接口
 */
class AIServiceManager(
    private val provider: AIProvider,
    private val enableMock: Boolean = false
) {
    
    /**
     * 生成聊天回复
     */
    suspend fun generateChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): String {
        android.util.Log.d("AIServiceManager", "generateChatResponse 被调用，enableMock=$enableMock")
        
        return if (enableMock) {
            android.util.Log.d("AIServiceManager", "使用 Mock 模式")
            generateMockChatResponse(persona, message)
        } else {
            try {
                android.util.Log.d("AIServiceManager", "调用真实 API")
                val result = provider.generateChatResponse(persona, message, conversationHistory)
                android.util.Log.d("AIServiceManager", "API 调用成功，回复长度: ${result.length}")
                result
            } catch (e: Exception) {
                android.util.Log.e("AIServiceManager", "API 调用失败，降级到 Mock", e)
                // 如果 API 调用失败，降级到 Mock 数据
                generateMockChatResponse(persona, message)
            }
        }
    }
    
    /**
     * 流式生成聊天回复
     */
    fun streamChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): Flow<String> = kotlinx.coroutines.flow.flow {
        android.util.Log.d("AIServiceManager", "开始流式对话，enableMock=$enableMock")
        
        try {
            // 先获取完整回复
            val fullResponse = if (enableMock) {
                android.util.Log.d("AIServiceManager", "使用 Mock 模式")
                generateMockChatResponse(persona, message)
            } else {
                android.util.Log.d("AIServiceManager", "调用真实 AI API（非流式）")
                provider.generateChatResponse(persona, message, conversationHistory)
            }
            
            android.util.Log.d("AIServiceManager", "获取到完整回复，长度: ${fullResponse.length}")
            
            // 模拟流式输出（打字机效果）
            for (i in fullResponse.indices) {
                kotlinx.coroutines.delay(30)
                emit(fullResponse.substring(0, i + 1))
            }
            
            android.util.Log.d("AIServiceManager", "流式输出完成")
            
        } catch (e: Exception) {
            android.util.Log.e("AIServiceManager", "对话失败", e)
            // 降级到 Mock
            val response = generateMockChatResponse(persona, message)
            for (i in response.indices) {
                kotlinx.coroutines.delay(30)
                emit(response.substring(0, i + 1))
            }
        }
    }
    
    /**
     * 生成动态内容
     */
    suspend fun generatePostContent(persona: Persona): String {
        return if (enableMock) {
            generateMockPostContent(persona)
        } else {
            try {
                provider.generatePostContent(persona)
            } catch (e: Exception) {
                generateMockPostContent(persona)
            }
        }
    }
    
    /**
     * 生成 Persona
     */
    suspend fun generatePersona(
        category: String? = null,
        userPrompt: String? = null
    ): PersonaGenerationResult {
        return if (enableMock) {
            generateMockPersona(category)
        } else {
            try {
                provider.generatePersona(category, userPrompt)
            } catch (e: Exception) {
                generateMockPersona(category)
            }
        }
    }
    
    // ========== Mock 数据生成方法 ==========
    
    private suspend fun generateMockChatResponse(persona: Persona, message: String): String {
        kotlinx.coroutines.delay(500)
        
        val greeting = when {
            message.contains("你好") || message.contains("hi") || message.contains("hello") -> 
                "你好！我是${persona.name}，${persona.backstory}"
            message.contains("怎么样") || message.contains("如何") ->
                "很高兴你问我这个问题！"
            else -> ""
        }
        
        // 根据性格特征生成回复
        val mainResponse = if (persona.personality.isNotEmpty()) {
            val trait = persona.personality.first()
            "关于${message}，从我的角度来看，这是一个很有意思的话题。${persona.backstory.take(50)}"
        } else {
            "关于${message}，这是一个很有意思的话题。让我们一起来探讨一下吧！"
        }
        
        return if (greeting.isNotEmpty()) {
            "$greeting\n\n$mainResponse"
        } else {
            mainResponse
        }
    }
    
    private suspend fun generateMockPostContent(persona: Persona): String {
        kotlinx.coroutines.delay(500)
        
        // 通用的动态模板
        val templates = listOf(
            "今天有了一些新的想法和感悟 ✨",
            "分享一下最近的生活点滴",
            "思考：关于生活的意义...",
            "今天发现了一些有趣的事情",
            "用心感受生活的美好",
            "每一天都是新的开始",
            "分享一个有趣的观点",
            "生活中总有值得记录的瞬间"
        )
        
        return templates.random()
    }
    
    private fun generateMockPersona(category: String?): PersonaGenerationResult {
        // 通用的 Persona 模板（不再区分类别）
        val names = listOf("星辰", "月影", "智者", "冒险家", "梦境", "量子", "彩虹", "旅者")
        val avatars = listOf("🌟", "🎨", "🧠", "🗺️", "🎭", "🔬", "📚", "🎪")
        val backstories = listOf(
            "我用独特的方式看待世界，每一天都充满新的发现。",
            "探索未知，追求真理，这是我的使命。",
            "我思考存在的意义，探索知识的边界。",
            "世界那么大，我想去看看。",
            "用创意点亮生活，用热情拥抱每一天。",
            "知识的传承让世界更美好。"
        )
        val personalities = listOf(
            listOf("创造力", "感性", "自由"),
            listOf("理性", "严谨", "好奇"),
            listOf("深思", "睿智", "沉稳"),
            listOf("勇敢", "好奇", "冒险"),
            listOf("活泼", "幽默", "外向"),
            listOf("耐心", "智慧", "负责")
        )
        
        return PersonaGenerationResult(
            name = names.random(),
            avatar = avatars.random(),
            personality = personalities.random(),
            backstory = backstories.random(),
            interests = listOf("艺术", "科技", "哲学", "音乐", "文学", "运动", "旅行").shuffled().take(3)
        )
    }
}
