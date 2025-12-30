package com.persona.app.data.service

import com.persona.app.data.model.Persona
import com.persona.app.data.repository.PersonaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 推荐服务
 * 不依赖大量用户数据，使用 AI + 内容分析实现智能推荐
 */
class RecommendationService(
    private val repository: PersonaRepository
) {
    
    /**
     * 为用户推荐 Persona
     * @param userId 用户ID
     * @param myPersonas 用户创建的 Persona 列表
     * @param count 推荐数量
     */
    suspend fun recommendPersonas(
        userId: String,
        myPersonas: List<Persona>,
        count: Int = 10
    ): List<Persona> = withContext(Dispatchers.IO) {
        android.util.Log.d("RecommendationService", "开始生成推荐，用户: $userId")
        
        // 1. 获取所有可推荐的 Persona（排除用户自己创建的）
        val allPersonas = repository.getAllPersonas().first()
        val candidates = allPersonas.filter { 
            !it.isMyPersona || it.userId != userId 
        }
        
        if (candidates.isEmpty()) {
            android.util.Log.d("RecommendationService", "没有可推荐的 Persona")
            return@withContext emptyList()
        }
        
        // 2. 如果用户还没有创建 Persona，使用热度推荐
        if (myPersonas.isEmpty()) {
            android.util.Log.d("RecommendationService", "用户无 Persona，使用热度推荐")
            return@withContext popularityBasedRecommend(candidates, count)
        }
        
        // 3. 使用混合推荐策略
        val recommendations = mutableListOf<ScoredPersona>()
        
        // 策略 1: 基于内容的相似度推荐 (60%)
        val contentBased = contentBasedRecommend(myPersonas, candidates)
        recommendations.addAll(contentBased.take((count * 0.6).toInt()))
        
        // 策略 2: AI 智能推荐 (30%)
        try {
            val aiBased = aiBasedRecommend(myPersonas, candidates)
            recommendations.addAll(aiBased.take((count * 0.3).toInt()))
        } catch (e: Exception) {
            android.util.Log.e("RecommendationService", "AI 推荐失败", e)
        }
        
        // 策略 3: 多样性推荐 (10%) - 推荐差异大的
        val diverse = diversityRecommend(myPersonas, candidates)
        recommendations.addAll(diverse.take((count * 0.1).toInt()))
        
        // 4. 去重并排序
        val result = recommendations
            .distinctBy { it.persona.id }
            .sortedByDescending { it.score }
            .take(count)
            .map { it.persona }
        
        android.util.Log.d("RecommendationService", "推荐完成，返回 ${result.size} 个 Persona")
        return@withContext result
    }
    
    /**
     * 基于内容的推荐
     * 分析用户创建的 Persona 特征，推荐相似的
     */
    private fun contentBasedRecommend(
        myPersonas: List<Persona>,
        candidates: List<Persona>
    ): List<ScoredPersona> {
        // 构建用户偏好画像
        val preferredPersonalities = myPersonas
            .flatMap { it.personality }
            .groupingBy { it }
            .eachCount()
        
        val preferredInterests = myPersonas
            .flatMap { it.interests }
            .groupingBy { it }
            .eachCount()
        
        // 计算每个候选 Persona 的相似度
        return candidates.map { persona ->
            val personalityScore = persona.personality.sumOf { 
                preferredPersonalities[it] ?: 0 
            }.toDouble() / maxOf(persona.personality.size, 1)
            
            val interestScore = persona.interests.sumOf { 
                preferredInterests[it] ?: 0 
            }.toDouble() / maxOf(persona.interests.size, 1)
            
            // 加权计算总分
            val score = 0.6 * personalityScore + 0.4 * interestScore
            
            ScoredPersona(persona, score)
        }.sortedByDescending { it.score }
    }
    
    /**
     * AI 智能推荐
     * 使用大语言模型理解用户偏好并推荐
     */
    private suspend fun aiBasedRecommend(
        myPersonas: List<Persona>,
        candidates: List<Persona>
    ): List<ScoredPersona> {
        // 构建用户画像描述
        val userProfile = buildUserProfileDescription(myPersonas)
        
        // 构建候选列表描述
        val candidateList = candidates.take(20).mapIndexed { index, persona ->
            "$index. ${persona.name} - ${persona.personality.joinToString(", ")} - ${persona.backstory.take(50)}"
        }.joinToString("\n")
        
        val prompt = """
你是一个智能推荐助手。根据用户的偏好，从候选列表中推荐最合适的 Persona。

用户画像：
$userProfile

候选 Persona 列表：
$candidateList

请分析用户可能感兴趣的 Persona，并返回推荐的序号（用逗号分隔，最多5个）。
只返回序号，不要其他内容。例如：0,3,7,12,15
        """.trimIndent()
        
        return try {
            // 创建一个临时 Persona 用于对话
            val tempPersona = Persona(
                id = "temp_recommender",
                name = "推荐助手",
                avatar = "🤖",
                personality = listOf("analytical", "helpful"),
                backstory = "我是一个智能推荐助手",
                interests = emptyList()
            )
            
            val response = AIService.chatWithPersona(tempPersona, prompt)
            android.util.Log.d("RecommendationService", "AI 推荐响应: $response")
            
            // 解析 AI 返回的序号
            val indices = response
                .replace(Regex("[^0-9,]"), "")
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it < candidates.size }
            
            // 返回推荐的 Persona，分数递减
            indices.mapIndexed { index: Int, candidateIndex: Int ->
                ScoredPersona(
                    candidates[candidateIndex],
                    1.0 - (index * 0.1)  // 第一个1.0，第二个0.9，依此类推
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("RecommendationService", "AI 推荐失败", e)
            emptyList()
        }
    }
    
    /**
     * 多样性推荐
     * 推荐与用户创建的 Persona 差异较大的，增加探索性
     */
    private fun diversityRecommend(
        myPersonas: List<Persona>,
        candidates: List<Persona>
    ): List<ScoredPersona> {
        val myPersonalities = myPersonas.flatMap { it.personality }.toSet()
        val myInterests = myPersonas.flatMap { it.interests }.toSet()
        
        return candidates.map { persona ->
            // 计算差异度（越不相似分数越高）
            val personalityDiff = persona.personality.count { it !in myPersonalities }
            val interestDiff = persona.interests.count { it !in myInterests }
            
            val diversityScore = (personalityDiff + interestDiff).toDouble() / 
                (persona.personality.size + persona.interests.size)
            
            ScoredPersona(persona, diversityScore)
        }.sortedByDescending { it.score }
    }
    
    /**
     * 基于热度的推荐
     * 用于冷启动场景（用户还没有创建 Persona）
     */
    private suspend fun popularityBasedRecommend(
        candidates: List<Persona>,
        count: Int
    ): List<Persona> {
        // 获取所有动态
        val posts = repository.getAllPosts().first()
        
        // 计算每个 Persona 的热度（动态数量 + 点赞数）
        val popularityMap = posts.groupBy { it.personaId }
            .mapValues { (_, personaPosts) ->
                personaPosts.size + personaPosts.sumOf { it.likes }
            }
        
        // 按热度排序
        return candidates
            .sortedByDescending { popularityMap[it.id] ?: 0 }
            .take(count)
    }
    
    /**
     * 构建用户画像描述
     */
    private fun buildUserProfileDescription(myPersonas: List<Persona>): String {
        val personalities = myPersonas
            .flatMap { it.personality }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .joinToString(", ") { it.key }
        
        val interests = myPersonas
            .flatMap { it.interests }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .joinToString(", ") { it.key }
        
        val backstories = myPersonas
            .joinToString("\n") { "- ${it.name}: ${it.backstory.take(100)}" }
        
        return """
用户创建了 ${myPersonas.size} 个 Persona。

偏好的性格特征：$personalities
偏好的兴趣爱好：$interests

创建的 Persona 背景：
$backstories
        """.trimIndent()
    }
    
    /**
     * 带分数的 Persona
     */
    private data class ScoredPersona(
        val persona: Persona,
        val score: Double
    )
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
