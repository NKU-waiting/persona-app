package com.persona.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.persona.app.data.model.PersonalityTrait
import com.persona.app.ui.viewmodel.PersonaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePersonaScreen(
    viewModel: PersonaViewModel,
    currentUserId: String = "default_user",
    onPersonaCreated: () -> Unit,
    onBack: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf("🌟") }
    var personality by remember { mutableStateOf("") }  // 改为文本输入
    var backstory by remember { mutableStateOf("") }
    var interests by remember { mutableStateOf("") }
    var greeting by remember { mutableStateOf("") }  // 新增开场白

    val avatarOptions = listOf("🌟", "🎨", "🧠", "🗺️", "🎭", "🔬", "📚", "🎪")
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("创建 Persona") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // AI 生成按钮
            Button(
                onClick = {
                    viewModel.generateRandomPersona(null) { generated ->
                        name = generated.name
                        avatar = generated.avatar
                        personality = generated.personality.joinToString(", ")
                        backstory = generated.backstory
                        interests = generated.interests.joinToString(", ")
                        greeting = "你好！我是${generated.name}，${generated.personality.firstOrNull() ?: "很高兴"}认识你！"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("✨ AI 一键生成")
            }

            // 名称
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("名称") },
                placeholder = { Text("给你的 Persona 起个名字") },
                modifier = Modifier.fillMaxWidth()
            )

            // 头像选择
            Text("头像", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                avatarOptions.forEach { emoji ->
                    Surface(
                        modifier = Modifier
                            .size(60.dp)
                            .clickable { avatar = emoji },
                        shape = RoundedCornerShape(30.dp),
                        color = if (avatar == emoji) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.surface,
                        border = ButtonDefaults.outlinedButtonBorder
                    ) {
                        Box(
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(emoji, fontSize = 32.sp)
                        }
                    }
                }
            }

            // 性格特征
            OutlinedTextField(
                value = personality,
                onValueChange = { personality = it },
                label = { Text("性格特征") },
                placeholder = { Text("例如：友善、幽默、富有创造力") },
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("用逗号分隔多个特征") }
            )

            // 人物设定（背景故事）
            OutlinedTextField(
                value = backstory,
                onValueChange = { backstory = it },
                label = { Text("人物设定") },
                placeholder = { Text("描述你的 Persona 的背景故事和人物设定") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            // 兴趣爱好
            OutlinedTextField(
                value = interests,
                onValueChange = { interests = it },
                label = { Text("兴趣爱好") },
                placeholder = { Text("例如：艺术, 音乐, 哲学") },
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("用逗号分隔多个兴趣") }
            )

            // 开场白
            OutlinedTextField(
                value = greeting,
                onValueChange = { greeting = it },
                label = { Text("开场白") },
                placeholder = { Text("例如：你好！我是小明，很高兴认识你！") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 3,
                supportingText = { Text("Persona 第一次与用户对话时的问候语") }
            )

            // 创建按钮
            Button(
                onClick = {
                    if (name.isNotBlank() && personality.isNotBlank()) {
                        viewModel.createPersona(
                            name = name,
                            avatar = avatar,
                            personality = personality.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            backstory = backstory,
                            interests = interests.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            greeting = greeting.ifBlank { "你好！很高兴认识你！" },
                            userId = currentUserId
                        )
                        onPersonaCreated()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && personality.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("创建 Persona")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
