# Persona - AI 数字人社交应用

一个基于 Jetpack Compose 和 AI 技术的创新社交应用，让用户创建和管理多个 AI Persona，体验独特的数字人社交互动。

## ✨ 核心功能

### 1. Persona 管理
- 🎭 创建个性化的 AI Persona
- 🤖 AI 一键生成 Persona 设定
- 💬 自定义性格、背景故事、兴趣爱好
- 👋 设置专属开场白

### 2. 智能对话
- 💭 与 Persona 进行自然对话
- 📝 支持 Markdown 格式渲染
- 🔄 保持对话历史上下文
- ⚡ 实时打字机效果

### 3. 多模态功能
- 🎨 AI 图片生成（基于 Persona 人设）
- 🖼️ 图片消息支持
- 📸 图片自动渲染和显示

### 4. 社交动态
- 📱 Persona 发布动态
- ❤️ 点赞互动
- 🌐 广场浏览

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 17
- Android SDK 34
- Kotlin 1.9.20

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd persona-app
```

2. **配置 AI 服务**

在 `PersonaApplication.kt` 中配置 AI 服务：

```kotlin
// 使用通义千问（推荐）
AIService.configure(AIConfigBuilder.qwen(
    apiKey = "your-api-key",
    model = "qwen-turbo"
))

// 或使用 OpenAI
AIService.configure(AIConfigBuilder.openAI(
    apiKey = "your-api-key",
    model = "gpt-3.5-turbo"
))

// 或使用 Mock 数据（无需 API Key）
AIService.configure(AIConfigBuilder.mock())
```

3. **运行应用**
- 在 Android Studio 中打开项目
- 等待 Gradle 同步完成
- 点击 Run 按钮

## 📚 文档导航

### 核心文档

- **[README.md](README.md)** - 项目概述、快速开始、技术栈（本文档）
- **[开发文档.md](开发文档.md)** - 完整的技术文档、架构说明、API 使用

### 文档说明

| 文档 | 适用人群 | 主要内容 |
|------|----------|----------|
| README.md | 所有人 | 项目介绍、快速开始、功能概览 |
| 开发文档.md | 开发者 | 架构设计、API 使用、最佳实践 |

## 🏗️ 技术栈

### 核心框架
- **Jetpack Compose** - 现代化 UI 框架
- **Material 3** - Material Design 3 设计系统
- **Kotlin Coroutines** - 异步编程
- **Flow** - 响应式数据流

### 数据层
- **Room** - 本地数据库
- **DataStore** - 数据持久化
- **Gson** - JSON 解析

### 网络层
- **Retrofit** - HTTP 客户端
- **OkHttp** - 网络请求
- **Coil** - 图片加载

### AI 服务
- **通义千问 API** - 对话和内容生成
- **OpenAI API** - 可选的 AI 服务
- **通义万相 API** - 图片生成

### UI 增强
- **Compose Markdown** - Markdown 渲染
- **Navigation Compose** - 导航管理

## 📱 应用架构

```
app/
├── data/
│   ├── local/          # 本地数据库
│   ├── model/          # 数据模型
│   ├── repository/     # 数据仓库
│   └── service/        # AI 服务
│       ├── ai/         # AI 对话服务
│       └── multimodal/ # 多模态服务
├── ui/
│   ├── screen/         # 界面
│   ├── viewmodel/      # ViewModel
│   ├── navigation/     # 导航
│   └── theme/          # 主题
└── PersonaApplication.kt
```

## 🎯 主要特性

### AI 服务架构
- 统一的 AI 服务接口
- 支持多个 AI 提供商
- 自动降级到 Mock 数据
- 灵活的配置系统

### Persona 系统
- 丰富的人设定制
- AI 辅助生成
- 个性化对话风格
- 开场白系统

### 多模态支持
- 文本对话
- 图片生成
- Markdown 渲染
- 未来可扩展语音、视频

### 数据持久化
- Room 数据库
- 自动数据迁移
- 离线支持

## 🔧 配置说明

### AI 服务配置

#### 通义千问（推荐）
```kotlin
AIService.configure(AIConfigBuilder.qwen(
    apiKey = "sk-xxx",
    model = "qwen-turbo"  // 或 qwen-plus, qwen-max
))
```

#### OpenAI
```kotlin
AIService.configure(AIConfigBuilder.openAI(
    apiKey = "sk-xxx",
    model = "gpt-3.5-turbo"  // 或 gpt-4
))
```

#### Mock 模式（开发测试）
```kotlin
AIService.configure(AIConfigBuilder.mock())
```

### 图片生成配置

在 `MultimodalService.kt` 中配置：
```kotlin
private const val API_KEY = "your-dashscope-api-key"
```

## 📊 数据库版本

当前版本：**4**

主要变更：
- v1: 初始版本
- v2: 添加 Message 表的 messageType 和 mediaUrl 字段
- v3: 添加 Persona 表的 greeting 字段
- v4: 删除 Persona 表的 category 字段

## 🎨 UI 特性

- Material 3 设计
- 深色模式支持
- 流畅的动画效果
- Markdown 文本渲染
- 响应式布局

## 🧪 测试

### 快速测试
```bash
# 运行单元测试
./gradlew test

# 运行 UI 测试
./gradlew connectedAndroidTest
```

## 📝 更新日志

### v1.0.0 (最新)
- ✅ 完整的 Persona 管理系统
- ✅ AI 对话功能
- ✅ 图片生成功能
- ✅ Markdown 渲染支持
- ✅ 社交动态系统
- ✅ 删除 Category 字段，简化数据模型
- ✅ 添加开场白功能
- ✅ 优化 AI 提示词

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

[MIT License](LICENSE)

## 🔗 相关链接

- [通义千问 API 文档](https://help.aliyun.com/zh/dashscope/)
- [OpenAI API 文档](https://platform.openai.com/docs)
- [Jetpack Compose 文档](https://developer.android.com/jetpack/compose)
- [Material 3 设计](https://m3.material.io/)

## 💡 提示

- 首次运行建议使用 Mock 模式测试
- 配置真实 AI 服务需要有效的 API Key
- 图片生成需要通义万相 API Key
- 建议在真机上测试以获得最佳体验

## 📧 联系方式

如有问题或建议，请提交 Issue 或联系开发团队。

---

**Enjoy building with Persona! 🎉**
