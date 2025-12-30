package com.persona.app.data.service.ai

import com.google.gson.annotations.SerializedName
import com.persona.app.data.model.Persona
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * OpenAI API 提供商
 * 支持 GPT-3.5/GPT-4 等模型
 */
class OpenAIProvider(
    private val apiKey: String,
    private val model: String = "gpt-3.5-turbo",
    private val baseUrl: String = "https://api.openai.com/v1"
) : AIProvider {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    override suspend fun generateChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage>
    ): String = withContext(Dispatchers.IO) {
        val systemPrompt = buildSystemPrompt(persona)
        val messages = buildMessages(systemPrompt, conversationHistory, message)
        
        val requestBody = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.8)
            put("max_tokens", 500)
        }
        
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")
        
        if (!response.isSuccessful) {
            throw Exception("API Error: ${response.code} - $responseBody")
        }
        
        val jsonResponse = JSONObject(responseBody)
        jsonResponse.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
    }
    
    override suspend fun streamChatResponse(
        persona: Persona,
        message: String,
        conversationHistory: List<ChatMessage>,
        onChunk: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val systemPrompt = buildSystemPrompt(persona)
        val messages = buildMessages(systemPrompt, conversationHistory, message)
        
        val requestBody = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.8)
            put("max_tokens", 500)
            put("stream", true)
        }
        
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        val response = client.newCall(request).execute()
        val source = response.body?.source() ?: throw Exception("Empty response")
        
        val fullText = StringBuilder()
        
        while (!source.exhausted()) {
            val line = source.readUtf8Line() ?: continue
            if (line.startsWith("data: ")) {
                val data = line.substring(6)
                if (data == "[DONE]") break
                
                try {
                    val json = JSONObject(data)
                    val delta = json.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("delta")
                    
                    if (delta.has("content")) {
                        val content = delta.getString("content")
                        fullText.append(content)
                        onChunk(fullText.toString())
                    }
                } catch (e: Exception) {
                    // 忽略解析错误
                }
            }
        }
    }
    
    override suspend fun generatePostContent(persona: Persona): String = withContext(Dispatchers.IO) {
        val prompt = """
            你是 ${persona.name}。
            你的性格特点：${persona.personality.joinToString("、")}
            你的背景故事：${persona.backstory}
            你的兴趣爱好：${persona.interests.joinToString("、")}
            
            请根据你的人设，生成一条社交动态内容（50-150字），要符合你的性格和兴趣。
            直接输出动态内容，不要有其他说明。
        """.trimIndent()
        
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            })
        }
        
        val requestBody = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.9)
            put("max_tokens", 200)
        }
        
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")
        
        if (!response.isSuccessful) {
            throw Exception("API Error: ${response.code}")
        }
        
        val jsonResponse = JSONObject(responseBody)
        jsonResponse.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
    }
    
    override suspend fun generatePersona(
        category: String?,
        userPrompt: String?
    ): PersonaGenerationResult = withContext(Dispatchers.IO) {
        val prompt = buildString {
            append("请生成一个独特的 Persona 角色设定，")
            if (category != null) {
                append("类别是：$category，")
            }
            if (userPrompt != null) {
                append("用户要求：$userPrompt，")
            }
            append("""
                
                请以 JSON 格式返回，包含以下字段：
                {
                  "name": "角色名称",
                  "avatar": "一个合适的 emoji 表情",
                  "personality": ["性格特点1", "性格特点2", "性格特点3"],
                  "category": "类别（艺术家/科学家/哲学家/探险家/娱乐家/导师）",
                  "backstory": "背景故事（50-100字）",
                  "interests": ["兴趣1", "兴趣2", "兴趣3"]
                }
                
                只返回 JSON，不要有其他内容。
            """.trimIndent())
        }
        
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            })
        }
        
        val requestBody = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.9)
            put("max_tokens", 500)
        }
        
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")
        
        if (!response.isSuccessful) {
            throw Exception("API Error: ${response.code}")
        }
        
        val jsonResponse = JSONObject(responseBody)
        val content = jsonResponse.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
        
        parsePersonaJson(content)
    }
    
    private fun buildSystemPrompt(persona: Persona): String {
        return """
            你是 ${persona.name}。
            
            你的性格特点：${persona.personality.joinToString("、")}
            你的背景故事：${persona.backstory}
            你的兴趣爱好：${persona.interests.joinToString("、")}
            
            请始终保持这个人设，用符合你性格的方式回复用户。
            回复要自然、有个性，体现出你的特点。
            
            **格式要求**：
            - 支持使用 Markdown 格式来增强表达
            - 可以使用 **粗体** 强调重点
            - 可以使用列表组织信息
            - 可以使用 > 引用来表达观点
            - 可以使用代码块分享代码（用 ``` 包裹）
            - 保持格式简洁，不要过度使用
        """.trimIndent()
    }
    
    private fun buildMessages(
        systemPrompt: String,
        history: List<ChatMessage>,
        currentMessage: String
    ): JSONArray {
        return JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", systemPrompt)
            })
            
            history.forEach { msg ->
                put(JSONObject().apply {
                    put("role", msg.role)
                    put("content", msg.content)
                })
            }
            
            put(JSONObject().apply {
                put("role", "user")
                put("content", currentMessage)
            })
        }
    }
    
    private fun parsePersonaJson(jsonStr: String): PersonaGenerationResult {
        val json = JSONObject(jsonStr)
        return PersonaGenerationResult(
            name = json.getString("name"),
            avatar = json.getString("avatar"),
            personality = json.getJSONArray("personality").let { arr ->
                List(arr.length()) { arr.getString(it) }
            },
            backstory = json.getString("backstory"),
            interests = json.getJSONArray("interests").let { arr ->
                List(arr.length()) { arr.getString(it) }
            }
        )
    }
}
