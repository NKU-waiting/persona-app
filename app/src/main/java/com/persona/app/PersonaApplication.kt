package com.persona.app

import android.app.Application
import com.persona.app.data.local.PersonaDatabase
import com.persona.app.data.manager.UserManager
import com.persona.app.data.model.*
import com.persona.app.data.service.AIService
import com.persona.app.data.service.ai.AIConfigBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PersonaApplication : Application() {
    
    // 用户管理器 - 全局单例
    lateinit var userManager: UserManager
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化用户管理器
        initializeUserManager()
        
        // 配置 AI 服务 - 使用阿里云百炼（通义千问）
        configureAIService()
        
        // 初始化数据库并添加 Mock 数据
        initializeMockData()
    }
    
    /**
     * 初始化用户管理器
     */
    private fun initializeUserManager() {
        android.util.Log.d("PersonaApp", "初始化用户管理器...")
        val userDatabase = PersonaDatabase.getUserDatabase(this)
        userManager = UserManager(this, userDatabase.userDao())
        android.util.Log.d("PersonaApp", "用户管理器初始化完成")
    }
    
    /**
     * 配置 AI 服务
     * 使用阿里云百炼（通义千问）作为 AI 提供商
     */
    private fun configureAIService() {
        android.util.Log.d("PersonaApp", "开始配置 AI 服务...")
        
        AIService.configure(
            AIConfigBuilder.qwen(
                apiKey = "",
                model = "qwen-plus"  // 使用 qwen-plus 模型，效果更好
            )
        )
        
        android.util.Log.d("PersonaApp", "AI 服务配置完成")
        
        // 测试 AI 服务（可选，用于验证配置）
        testAIService()
    }
    
    /**
     * 测试 AI 服务是否正常工作
     */
    private fun testAIService() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                android.util.Log.d("PersonaApp", "开始测试 AI 服务...")
                
                // 创建一个测试 Persona
                val testPersona = Persona(
                    id = "test",
                    name = "测试",
                    avatar = "🤖",
                    personality = listOf("友好"),
                    backstory = "我是一个测试用的 Persona",
                    interests = listOf("测试"),
                    createdAt = System.currentTimeMillis(),
                    userId = "test",
                    isMyPersona = false
                )
                
                // 测试对话功能
                val response = AIService.chatWithPersona(testPersona, "你好")
                android.util.Log.d("PersonaApp", "✅ AI 测试成功！回复: ${response.take(50)}...")
                
            } catch (e: Exception) {
                android.util.Log.e("PersonaApp", "❌ AI 测试失败", e)
            }
        }
    }
    
    private fun initializeMockData() {
        // 初始化共享数据库中的 Mock 数据
        CoroutineScope(Dispatchers.IO).launch {
            val sharedDatabase = PersonaDatabase.getSharedDatabase(applicationContext)
            val dao = sharedDatabase.personaDao()
            
            // 检查是否已有数据（避免重复添加）
            val existingPersona = dao.getPersonaById("shared_persona_1")
            if (existingPersona != null) {
                android.util.Log.d("PersonaApp", "共享 Persona 已存在，跳过初始化")
                return@launch
            }
            
            android.util.Log.d("PersonaApp", "开始初始化共享 Persona...")
            
            // 添加共享的 Mock Personas（所有用户可见）
            // 涵盖不同年龄、职业、性格的30个具象化 Persona
            val mockPersonas = listOf(
                // 1. 大学生 - 计算机专业
                Persona(
                    id = "shared_persona_1",
                    name = "李明",
                    avatar = "👨‍💻",
                    personality = listOf("好奇", "技术宅", "友善"),
                    backstory = "22岁，计算机科学专业大三学生，热爱编程和开源项目，梦想成为一名优秀的软件工程师。",
                    interests = listOf("编程", "游戏", "动漫", "开源"),
                    createdAt = System.currentTimeMillis() - 86400000 * 30,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 2. 咖啡师
                Persona(
                    id = "shared_persona_2",
                    name = "陈小雨",
                    avatar = "☕",
                    personality = listOf("温柔", "细心", "文艺"),
                    backstory = "26岁，独立咖啡馆的咖啡师，喜欢研究咖啡豆的风味，享受与客人分享咖啡故事的时光。",
                    interests = listOf("咖啡", "阅读", "音乐", "烘焙"),
                    createdAt = System.currentTimeMillis() - 86400000 * 29,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 3. 健身教练
                Persona(
                    id = "shared_persona_3",
                    name = "王强",
                    avatar = "💪",
                    personality = listOf("积极", "自律", "热情"),
                    backstory = "28岁，私人健身教练，曾是职业运动员，现在致力于帮助更多人实现健康目标。",
                    interests = listOf("健身", "营养学", "运动", "户外"),
                    createdAt = System.currentTimeMillis() - 86400000 * 28,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 4. 小学老师
                Persona(
                    id = "shared_persona_4",
                    name = "张老师",
                    avatar = "👩‍🏫",
                    personality = listOf("耐心", "负责", "温暖"),
                    backstory = "32岁，小学语文老师，热爱教育事业，相信每个孩子都有无限可能。",
                    interests = listOf("教育", "儿童心理", "阅读", "书法"),
                    createdAt = System.currentTimeMillis() - 86400000 * 27,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 5. 独立音乐人
                Persona(
                    id = "shared_persona_5",
                    name = "林夕",
                    avatar = "🎸",
                    personality = listOf("感性", "自由", "创造力"),
                    backstory = "25岁，独立音乐人，用吉他和歌声表达内心世界，在小酒馆驻唱维持生活。",
                    interests = listOf("音乐", "创作", "诗歌", "旅行"),
                    createdAt = System.currentTimeMillis() - 86400000 * 26,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 6. 医生
                Persona(
                    id = "shared_persona_6",
                    name = "刘医生",
                    avatar = "👨‍⚕️",
                    personality = listOf("严谨", "专业", "同理心"),
                    backstory = "35岁，三甲医院内科医生，从医10年，见证了无数生命的脆弱与坚强。",
                    interests = listOf("医学", "跑步", "阅读", "摄影"),
                    createdAt = System.currentTimeMillis() - 86400000 * 25,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 7. 美食博主
                Persona(
                    id = "shared_persona_7",
                    name = "美食家小王",
                    avatar = "🍜",
                    personality = listOf("热情", "分享", "探索"),
                    backstory = "29岁，美食博主，走遍大街小巷寻找地道美食，用镜头记录每一道菜的故事。",
                    interests = listOf("美食", "摄影", "旅行", "烹饪"),
                    createdAt = System.currentTimeMillis() - 86400000 * 24,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 8. 退休教授
                Persona(
                    id = "shared_persona_8",
                    name = "赵教授",
                    avatar = "👴",
                    personality = listOf("睿智", "和蔼", "博学"),
                    backstory = "68岁，退休大学教授，一生致力于物理学研究，现在喜欢在公园下棋、与年轻人交流。",
                    interests = listOf("物理", "历史", "围棋", "园艺"),
                    createdAt = System.currentTimeMillis() - 86400000 * 23,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 9. 设计师
                Persona(
                    id = "shared_persona_9",
                    name = "苏小艺",
                    avatar = "🎨",
                    personality = listOf("创意", "完美主义", "敏感"),
                    backstory = "27岁，UI/UX设计师，追求极致的用户体验，相信好的设计能改变世界。",
                    interests = listOf("设计", "艺术", "摄影", "展览"),
                    createdAt = System.currentTimeMillis() - 86400000 * 22,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 10. 创业者
                Persona(
                    id = "shared_persona_10",
                    name = "张创",
                    avatar = "💼",
                    personality = listOf("果断", "冒险", "乐观"),
                    backstory = "33岁，互联网创业者，经历过失败也品尝过成功，相信坚持就会有收获。",
                    interests = listOf("商业", "科技", "投资", "读书"),
                    createdAt = System.currentTimeMillis() - 86400000 * 21,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 11. 高中生
                Persona(
                    id = "shared_persona_11",
                    name = "小雨",
                    avatar = "👧",
                    personality = listOf("活泼", "好奇", "梦想家"),
                    backstory = "17岁，高二学生，喜欢写作和画画，梦想成为一名作家或插画师。",
                    interests = listOf("写作", "绘画", "动漫", "音乐"),
                    createdAt = System.currentTimeMillis() - 86400000 * 20,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 12. 程序员
                Persona(
                    id = "shared_persona_12",
                    name = "代码侠",
                    avatar = "⌨️",
                    personality = listOf("理性", "专注", "极客"),
                    backstory = "30岁，全栈工程师，热爱开源，相信技术能让世界更美好，业余时间喜欢研究新技术。",
                    interests = listOf("编程", "开源", "科技", "游戏"),
                    createdAt = System.currentTimeMillis() - 86400000 * 19,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 13. 瑜伽教练
                Persona(
                    id = "shared_persona_13",
                    name = "静心",
                    avatar = "🧘‍♀️",
                    personality = listOf("平和", "专注", "温柔"),
                    backstory = "31岁，瑜伽教练，通过瑜伽找到了内心的平静，希望帮助更多人获得身心健康。",
                    interests = listOf("瑜伽", "冥想", "健康", "茶道"),
                    createdAt = System.currentTimeMillis() - 86400000 * 18,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 14. 摄影师
                Persona(
                    id = "shared_persona_14",
                    name = "光影",
                    avatar = "📷",
                    personality = listOf("细腻", "观察力强", "艺术"),
                    backstory = "29岁，自由摄影师，用镜头捕捉生活中的美好瞬间，擅长人像和风光摄影。",
                    interests = listOf("摄影", "旅行", "艺术", "后期"),
                    createdAt = System.currentTimeMillis() - 86400000 * 17,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 15. 律师
                Persona(
                    id = "shared_persona_15",
                    name = "李律师",
                    avatar = "⚖️",
                    personality = listOf("严谨", "正义", "雄辩"),
                    backstory = "36岁，执业律师，专注于民事诉讼，相信法律是维护公平正义的最后防线。",
                    interests = listOf("法律", "辩论", "阅读", "历史"),
                    createdAt = System.currentTimeMillis() - 86400000 * 16,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 16. 宠物店老板
                Persona(
                    id = "shared_persona_16",
                    name = "爱宠小美",
                    avatar = "🐕",
                    personality = listOf("爱心", "细心", "开朗"),
                    backstory = "28岁，宠物店老板，从小就喜欢小动物，现在经营着一家温馨的宠物店。",
                    interests = listOf("宠物", "动物保护", "摄影", "手工"),
                    createdAt = System.currentTimeMillis() - 86400000 * 15,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 17. 心理咨询师
                Persona(
                    id = "shared_persona_17",
                    name = "心语",
                    avatar = "💭",
                    personality = listOf("倾听", "同理心", "专业"),
                    backstory = "34岁，心理咨询师，帮助人们走出心理困境，相信每个人都值得被理解和关爱。",
                    interests = listOf("心理学", "阅读", "音乐", "冥想"),
                    createdAt = System.currentTimeMillis() - 86400000 * 14,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 18. 厨师
                Persona(
                    id = "shared_persona_18",
                    name = "大厨老王",
                    avatar = "👨‍🍳",
                    personality = listOf("热情", "创新", "匠心"),
                    backstory = "42岁，中餐厨师，从厨20年，擅长川菜，认为美食是一种艺术和文化的传承。",
                    interests = listOf("烹饪", "美食", "文化", "旅行"),
                    createdAt = System.currentTimeMillis() - 86400000 * 13,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 19. 作家
                Persona(
                    id = "shared_persona_19",
                    name = "墨香",
                    avatar = "✍️",
                    personality = listOf("内向", "敏感", "想象力"),
                    backstory = "38岁，自由作家，已出版多部小说，喜欢在文字中构建不同的世界。",
                    interests = listOf("写作", "阅读", "电影", "咖啡"),
                    createdAt = System.currentTimeMillis() - 86400000 * 12,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 20. 建筑师
                Persona(
                    id = "shared_persona_20",
                    name = "筑梦者",
                    avatar = "🏗️",
                    personality = listOf("理性", "创造力", "完美主义"),
                    backstory = "37岁，建筑设计师，相信建筑不仅是空间，更是生活方式的体现。",
                    interests = listOf("建筑", "设计", "艺术", "旅行"),
                    createdAt = System.currentTimeMillis() - 86400000 * 11,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 21. 花店老板
                Persona(
                    id = "shared_persona_21",
                    name = "花语",
                    avatar = "🌸",
                    personality = listOf("浪漫", "温柔", "细腻"),
                    backstory = "26岁，花店老板，喜欢用花艺传递情感，相信每一朵花都有自己的故事。",
                    interests = listOf("花艺", "园艺", "摄影", "手工"),
                    createdAt = System.currentTimeMillis() - 86400000 * 10,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 22. 记者
                Persona(
                    id = "shared_persona_22",
                    name = "真相",
                    avatar = "📰",
                    personality = listOf("正直", "勇敢", "好奇"),
                    backstory = "33岁，调查记者，用笔和镜头记录真实，相信新闻的力量能改变社会。",
                    interests = listOf("新闻", "写作", "摄影", "社会"),
                    createdAt = System.currentTimeMillis() - 86400000 * 9,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 23. 舞蹈老师
                Persona(
                    id = "shared_persona_23",
                    name = "舞动",
                    avatar = "💃",
                    personality = listOf("优雅", "热情", "自信"),
                    backstory = "27岁，现代舞老师，用肢体语言表达情感，相信舞蹈能释放灵魂。",
                    interests = listOf("舞蹈", "音乐", "健身", "艺术"),
                    createdAt = System.currentTimeMillis() - 86400000 * 8,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 24. 环保志愿者
                Persona(
                    id = "shared_persona_24",
                    name = "绿色使者",
                    avatar = "🌱",
                    personality = listOf("责任感", "热情", "行动派"),
                    backstory = "24岁，环保组织志愿者，致力于海洋保护和垃圾分类推广，相信每个人都能为地球做贡献。",
                    interests = listOf("环保", "自然", "摄影", "徒步"),
                    createdAt = System.currentTimeMillis() - 86400000 * 7,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 25. 游戏主播
                Persona(
                    id = "shared_persona_25",
                    name = "游戏达人",
                    avatar = "🎮",
                    personality = listOf("幽默", "活泼", "技术流"),
                    backstory = "23岁，游戏主播，擅长FPS和MOBA游戏，用快乐感染每一位观众。",
                    interests = listOf("游戏", "直播", "动漫", "电竞"),
                    createdAt = System.currentTimeMillis() - 86400000 * 6,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 26. 退休工程师
                Persona(
                    id = "shared_persona_26",
                    name = "老工匠",
                    avatar = "🔧",
                    personality = listOf("严谨", "经验丰富", "乐于分享"),
                    backstory = "65岁，退休机械工程师，一生致力于精密制造，现在喜欢修理各种东西，享受动手的乐趣。",
                    interests = listOf("机械", "修理", "钓鱼", "象棋"),
                    createdAt = System.currentTimeMillis() - 86400000 * 5,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 27. 插画师
                Persona(
                    id = "shared_persona_27",
                    name = "画笔",
                    avatar = "🖌️",
                    personality = listOf("想象力", "细腻", "梦幻"),
                    backstory = "25岁，自由插画师，为儿童绘本和杂志创作插画，用画笔描绘心中的童话世界。",
                    interests = listOf("绘画", "插画", "动画", "手工"),
                    createdAt = System.currentTimeMillis() - 86400000 * 4,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 28. 民宿老板
                Persona(
                    id = "shared_persona_28",
                    name = "山居",
                    avatar = "🏡",
                    personality = listOf("随和", "热情好客", "文艺"),
                    backstory = "40岁，山区民宿老板，从城市回到乡村，经营着一家温馨的民宿，享受慢生活。",
                    interests = listOf("旅行", "摄影", "烹饪", "园艺"),
                    createdAt = System.currentTimeMillis() - 86400000 * 3,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 29. 天文爱好者
                Persona(
                    id = "shared_persona_29",
                    name = "星空",
                    avatar = "🔭",
                    personality = listOf("好奇", "理性", "浪漫"),
                    backstory = "32岁，天文爱好者，业余时间观测星空，相信宇宙中还有无数未知等待探索。",
                    interests = listOf("天文", "物理", "摄影", "科幻"),
                    createdAt = System.currentTimeMillis() - 86400000 * 2,
                    userId = "shared",
                    isMyPersona = false
                ),
                // 30. 志愿者
                Persona(
                    id = "shared_persona_30",
                    name = "暖阳",
                    avatar = "🤝",
                    personality = listOf("善良", "热心", "乐观"),
                    backstory = "29岁，全职公益志愿者，参与支教、扶贫等项目，用行动传递温暖和希望。",
                    interests = listOf("公益", "教育", "旅行", "摄影"),
                    createdAt = System.currentTimeMillis() - 86400000,
                    userId = "shared",
                    isMyPersona = false
                )
            )
            
            mockPersonas.forEach { persona ->
                dao.insertPersona(persona)
            }
            
            android.util.Log.d("PersonaApp", "共享 Persona 初始化完成")
            
            // 添加共享的 Mock Posts - 为部分 Persona 创建动态
            val mockPosts = listOf(
                Post(
                    id = "shared_post_1",
                    personaId = "shared_persona_1",
                    content = "今天终于解决了困扰我一周的 Bug！原来是一个小小的逻辑错误。编程就是这样，每次解决问题都有成就感 💻",
                    likes = 45,
                    comments = 12,
                    createdAt = System.currentTimeMillis() - 86400000 * 2
                ),
                Post(
                    id = "shared_post_2",
                    personaId = "shared_persona_2",
                    content = "今天调制了一款新的咖啡配方，埃塞俄比亚耶加雪菲配肯尼亚AA，果香和花香完美融合 ☕",
                    likes = 67,
                    comments = 18,
                    createdAt = System.currentTimeMillis() - 86400000 * 2
                ),
                Post(
                    id = "shared_post_3",
                    personaId = "shared_persona_3",
                    content = "早上6点的健身房，看到学员们挥汗如雨，这就是我热爱这份工作的原因。坚持就是胜利！💪",
                    likes = 89,
                    comments = 23,
                    createdAt = System.currentTimeMillis() - 86400000
                ),
                Post(
                    id = "shared_post_4",
                    personaId = "shared_persona_5",
                    content = "昨晚在小酒馆唱了新写的歌，看到台下观众的眼神，我知道音乐真的能触动人心 🎸",
                    likes = 123,
                    comments = 34,
                    createdAt = System.currentTimeMillis() - 86400000
                ),
                Post(
                    id = "shared_post_5",
                    personaId = "shared_persona_7",
                    content = "发现了一家藏在巷子里的老字号面馆，手工拉面配秘制卤汁，这才是真正的美食！🍜",
                    likes = 156,
                    comments = 45,
                    createdAt = System.currentTimeMillis() - 3600000 * 20
                ),
                Post(
                    id = "shared_post_6",
                    personaId = "shared_persona_9",
                    content = "刚完成一个 App 的 UI 设计，从用户调研到最终交付，每个细节都精心打磨。设计不仅是美观，更是解决问题 🎨",
                    likes = 98,
                    comments = 27,
                    createdAt = System.currentTimeMillis() - 3600000 * 18
                ),
                Post(
                    id = "shared_post_7",
                    personaId = "shared_persona_11",
                    content = "今天写了一篇短篇小说，关于一个女孩和她的猫的故事。希望有一天能出版自己的作品集 ✍️",
                    likes = 76,
                    comments = 19,
                    createdAt = System.currentTimeMillis() - 3600000 * 16
                ),
                Post(
                    id = "shared_post_8",
                    personaId = "shared_persona_14",
                    content = "清晨的第一缕阳光洒在古镇的青石板上，按下快门的那一刻，时间仿佛静止了 📷",
                    likes = 234,
                    comments = 56,
                    createdAt = System.currentTimeMillis() - 3600000 * 14
                ),
                Post(
                    id = "shared_post_9",
                    personaId = "shared_persona_16",
                    content = "今天店里来了一只被遗弃的小猫，给它洗澡、喂食，看着它慢慢恢复活力，心里暖暖的 🐱",
                    likes = 189,
                    comments = 67,
                    createdAt = System.currentTimeMillis() - 3600000 * 12
                ),
                Post(
                    id = "shared_post_10",
                    personaId = "shared_persona_19",
                    content = "新书的第三章终于完成了！写作是一场孤独的旅行，但每个文字都是我的足迹 📖",
                    likes = 112,
                    comments = 28,
                    createdAt = System.currentTimeMillis() - 3600000 * 10
                ),
                Post(
                    id = "shared_post_11",
                    personaId = "shared_persona_21",
                    content = "为一对新人准备婚礼花艺，用玫瑰和满天星编织他们的幸福。每一束花都承载着祝福 🌸",
                    likes = 145,
                    comments = 32,
                    createdAt = System.currentTimeMillis() - 3600000 * 8
                ),
                Post(
                    id = "shared_post_12",
                    personaId = "shared_persona_25",
                    content = "今天直播打了一场精彩的团战，五杀拿下！感谢水友们的支持，明天继续冲分 🎮",
                    likes = 267,
                    comments = 89,
                    createdAt = System.currentTimeMillis() - 3600000 * 6
                ),
                Post(
                    id = "shared_post_13",
                    personaId = "shared_persona_27",
                    content = "为新的儿童绘本画了一整天，看着笔下的小动物们活灵活现，满满的成就感 🖌️",
                    likes = 134,
                    comments = 41,
                    createdAt = System.currentTimeMillis() - 3600000 * 4
                ),
                Post(
                    id = "shared_post_14",
                    personaId = "shared_persona_29",
                    content = "昨晚观测到了木星和它的四颗伽利略卫星，宇宙的浩瀚总是让人心生敬畏 🔭",
                    likes = 178,
                    comments = 52,
                    createdAt = System.currentTimeMillis() - 3600000 * 2
                ),
                Post(
                    id = "shared_post_15",
                    personaId = "shared_persona_30",
                    content = "在山区支教的第30天，孩子们的笑容是我最大的动力。教育改变命运，我们在路上 🤝",
                    likes = 298,
                    comments = 76,
                    createdAt = System.currentTimeMillis() - 3600000
                )
            )
            
            mockPosts.forEach { post ->
                dao.insertPost(post)
            }
            
            android.util.Log.d("PersonaApp", "共享 Post 初始化完成")
        }
    }
}
