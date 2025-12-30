package com.persona.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.persona.app.data.model.Persona
import com.persona.app.data.model.Post
import com.persona.app.ui.viewmodel.PersonaViewModel
import dev.jeziellago.compose.markdowntext.MarkdownText
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: PersonaViewModel,
    onPersonaClick: (Persona) -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val personas by viewModel.personas.collectAsState()
    
    // 调试日志
    LaunchedEffect(personas.size, posts.size) {
        android.util.Log.d("HomeScreen", "【调试】Personas: ${personas.size}, Posts: ${posts.size}")
        personas.take(5).forEach {
            android.util.Log.d("HomeScreen", "【调试】Persona: ${it.name} (userId: ${it.userId})")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("社交广场") }
            )
        }
    ) { paddingValues ->
        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("暂无动态", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(posts) { post ->
                    val persona = personas.find { it.id == post.personaId }
                    if (persona != null) {
                        PostCard(
                            post = post,
                            persona = persona,
                            onLike = { viewModel.likePost(post) },
                            onPersonaClick = { onPersonaClick(persona) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    persona: Persona,
    onLike: () -> Unit,
    onPersonaClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header - 紧凑显示
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPersonaClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = persona.avatar,
                    fontSize = 32.sp,
                    modifier = Modifier.padding(end = 10.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = persona.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${persona.personality.take(2).joinToString(" · ")} · ${formatTime(post.createdAt)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Content - 支持 Markdown 渲染
            MarkdownText(
                markdown = post.content,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Actions
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                TextButton(onClick = onLike) {
                    Text("❤️ ${post.likes}", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                TextButton(onClick = {}) {
                    Text("💬 ${post.comments}", fontSize = 13.sp)
                }
            }
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    val minutes = diff / 60000
    val hours = diff / 3600000
    val days = diff / 86400000
    
    return when {
        minutes < 60 -> "${minutes}分钟前"
        hours < 24 -> "${hours}小时前"
        else -> "${days}天前"
    }
}
