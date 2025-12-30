package com.persona.app.data.service.multimodal

import android.util.Log
import com.persona.app.data.model.Persona
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * 多模态服务
 * 支持文生图、文生音乐等功能
 */
object MultimodalService {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
    
    private const val API_KEY = "sk-"
    private const val IMAGE_API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis"
    
    /**
     * 根据 Persona 人设生成图片
     * @param persona Persona 实体
     * @param prompt 图片描述（可选，如果为空则根据人设自动生成）
     * @return 图片 URL
     */
    suspend fun generateImage(persona: Persona, prompt: String? = null): String = withContext(Dispatchers.IO) {
        Log.d("MultimodalService", "开始生成图片，Persona: ${persona.name}")
        
        // 根据 Persona 人设生成图片提示词
        val imagePrompt = prompt ?: buildImagePrompt(persona)
        Log.d("MultimodalService", "图片提示词: $imagePrompt")
        
        // 使用异步模式
        val requestBody = JSONObject().apply {
            put("model", "wanx-v1")
            put("input", JSONObject().apply {
                put("prompt", imagePrompt)
            })
            put("parameters", JSONObject().apply {
                put("style", "<auto>")
                put("size", "1024*1024")
                put("n", 1)
            })
        }
        
        val request = Request.Builder()
            .url(IMAGE_API_URL)
            .addHeader("Authorization", "Bearer $API_KEY")
            .addHeader("Content-Type", "application/json")
            .addHeader("X-DashScope-Async", "enable")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        try {
            Log.d("MultimodalService", "提交异步任务...")
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: throw Exception("Empty response")
            
            Log.d("MultimodalService", "提交响应状态: ${response.code}")
            Log.d("MultimodalService", "提交响应内容: $responseBody")
            
            if (!response.isSuccessful) {
                throw Exception("API Error: ${response.code} - $responseBody")
            }
            
            val jsonResponse = JSONObject(responseBody)
            val output = jsonResponse.getJSONObject("output")
            val taskId = output.getString("task_id")
            
            Log.d("MultimodalService", "任务 ID: $taskId")
            
            // 轮询获取结果
            return@withContext pollImageResult(taskId)
            
        } catch (e: Exception) {
            Log.e("MultimodalService", "图片生成失败", e)
            throw e
        }
    }
    
    /**
     * 轮询异步任务结果
     */
    private suspend fun pollImageResult(taskId: String): String = withContext(Dispatchers.IO) {
        val maxAttempts = 60 // 最多尝试 60 次
        val delayMs = 2000L // 每次间隔 2 秒
        
        val getTaskUrl = "https://dashscope.aliyuncs.com/api/v1/tasks/$taskId"
        
        for (attempt in 0 until maxAttempts) {
            Log.d("MultimodalService", "轮询任务状态，尝试 ${attempt + 1}/$maxAttempts")
            
            kotlinx.coroutines.delay(delayMs)
            
            val request = Request.Builder()
                .url(getTaskUrl)
                .addHeader("Authorization", "Bearer $API_KEY")
                .get()
                .build()
            
            try {
                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()
                
                if (responseBody == null) {
                    Log.w("MultimodalService", "响应体为空，继续重试")
                    continue
                }
                
                Log.d("MultimodalService", "轮询响应: $responseBody")
                
                if (response.isSuccessful) {
                    val jsonResponse = JSONObject(responseBody)
                    val output = jsonResponse.getJSONObject("output")
                    val taskStatus = output.getString("task_status")
                    
                    Log.d("MultimodalService", "任务状态: $taskStatus")
                    
                    when (taskStatus) {
                        "SUCCEEDED" -> {
                            val results = output.getJSONArray("results")
                            val imageUrl = results.getJSONObject(0).getString("url")
                            Log.d("MultimodalService", "图片生成成功: $imageUrl")
                            return@withContext imageUrl
                        }
                        "FAILED" -> {
                            val message = if (output.has("message")) output.getString("message") else "未知错误"
                            throw Exception("图片生成失败: $message")
                        }
                        "PENDING", "RUNNING" -> {
                            // 继续等待
                            Log.d("MultimodalService", "任务进行中，继续等待...")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MultimodalService", "轮询出错: ${e.message}")
            }
        }
        
        throw Exception("图片生成超时（已等待 ${maxAttempts * delayMs / 1000} 秒）")
    }
    

    
    /**
     * 根据 Persona 人设构建图片提示词
     */
    private fun buildImagePrompt(persona: Persona): String {
        // 根据性格特征和背景故事生成提示词
        val personalityDesc = persona.personality.joinToString("、")
        val interestsDesc = persona.interests.joinToString("、")
        
        return "一幅充满${personalityDesc}特质的画作，主题与${interestsDesc}相关，色彩丰富，富有想象力和个性"
    }
    
    /**
     * 生成语音（占位实现）
     * 注：完整实现需要集成语音合成 API
     */
    suspend fun generateVoice(persona: Persona, text: String): String {
        Log.d("MultimodalService", "语音生成功能待实现")
        // 返回占位 URL
        return "https://example.com/voice.mp3"
    }
    
    /**
     * 生成音乐（占位实现）
     * 注：完整实现需要集成音乐生成 API
     */
    suspend fun generateMusic(persona: Persona, description: String): String {
        Log.d("MultimodalService", "音乐生成功能待实现")
        // 返回占位 URL
        return "https://example.com/music.mp3"
    }
}
