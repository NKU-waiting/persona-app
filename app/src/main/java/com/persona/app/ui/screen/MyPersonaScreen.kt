package com.persona.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.persona.app.data.model.Persona
import com.persona.app.ui.viewmodel.PersonaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPersonaScreen(
    viewModel: PersonaViewModel,
    currentUser: com.persona.app.data.model.User?,
    onCreateClick: () -> Unit,
    onChatClick: (Persona) -> Unit,
    onGeneratePost: (Persona) -> Unit,
    onAccountManagement: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val allPersonas by viewModel.personas.collectAsState()
    
    // 过滤出当前用户的 Persona
    val myPersonas = allPersonas.filter { it.isMyPersona && it.userId == (currentUser?.id ?: "default_user") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Icon(Icons.Default.Add, contentDescription = "创建")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 账户信息卡片 - 始终显示
            item {
                AccountInfoCard(
                    user = currentUser,
                    onManageAccount = onAccountManagement
                )
            }
            
            // Persona 列表
            if (myPersonas.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                "还没有创建 Persona",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "创建你的第一个数字分身",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onCreateClick) {
                                Text("创建 Persona")
                            }
                        }
                    }
                }
            } else {
                // 显示所有 Persona
                items(myPersonas) { persona ->
                    PersonaDetailCard(
                        persona = persona,
                        onChatClick = { onChatClick(persona) },
                        onGeneratePost = { onGeneratePost(persona) }
                    )
                }
                
                // 生成的内容卡片
                item {
                    val generatedContent = uiState.generatedContent
                    if (generatedContent != null && myPersonas.isNotEmpty()) {
                        GeneratedContentCard(
                            content = generatedContent,
                            onPublish = {
                                viewModel.createPost(generatedContent, myPersonas.first().id)
                                viewModel.clearGeneratedContent()
                            },
                            onDismiss = { viewModel.clearGeneratedContent() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PersonaDetailCard(
    persona: Persona,
    onChatClick: () -> Unit,
    onGeneratePost: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar and Name - 紧凑显示
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(persona.avatar, fontSize = 48.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        persona.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        persona.personality.take(2).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Backstory - 限制行数
            Text(
                persona.backstory,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onChatClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("💬 对话")
                }
                OutlinedButton(
                    onClick = onGeneratePost,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("✨ 生成动态")
                }
            }
        }
    }
}

@Composable
fun GeneratedContentCard(
    content: String,
    onPublish: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "AI 生成的动态",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                content,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPublish,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("发布")
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("取消")
                }
            }
        }
    }
}


/**
 * 账户信息卡片
 */
@Composable
fun AccountInfoCard(
    user: com.persona.app.data.model.User?,
    onManageAccount: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 头像
                Text(
                    text = user?.avatar ?: "👤",
                    style = MaterialTheme.typography.headlineMedium
                )

                // 用户信息
                Column {
                    Text(
                        text = user?.displayName ?: "未登录",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (user?.isGuest == true) "游客账户" else user?.username ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // 管理按钮
            TextButton(onClick = onManageAccount) {
                Text("管理")
            }
        }
    }
}
