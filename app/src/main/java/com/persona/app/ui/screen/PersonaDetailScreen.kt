package com.persona.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaDetailScreen(
    personaId: String,
    viewModel: PersonaViewModel,
    onChatClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    var persona by remember { mutableStateOf<Persona?>(null) }

    LaunchedEffect(personaId) {
        persona = viewModel.getPersonaById(personaId)
    }

    if (persona == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val personaPosts = posts.filter { it.personaId == personaId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Persona 详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PersonaInfoCard(
                    persona = persona!!,
                    onChatClick = { onChatClick(personaId) }
                )
            }

            item {
                Text(
                    "Ta 的动态",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (personaPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "暂无动态",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                items(personaPosts) { post ->
                    PostCard(
                        post = post,
                        persona = persona!!,
                        onLike = { viewModel.likePost(post) },
                        onPersonaClick = {}
                    )
                }
            }
        }
    }
}

@Composable
fun PersonaInfoCard(
    persona: Persona,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar and Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(persona.avatar, fontSize = 64.sp)
                Column {
                    Text(
                        persona.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        persona.personality.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Backstory
            Text(
                persona.backstory,
                style = MaterialTheme.typography.bodyLarge
            )

            // Personality
            Text("性格特点", fontWeight = FontWeight.Bold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                persona.personality.forEach { trait ->
                    AssistChip(
                        onClick = {},
                        label = { Text(trait) }
                    )
                }
            }

            // Interests
            if (persona.interests.isNotEmpty()) {
                Text("兴趣爱好", fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    persona.interests.take(3).forEach { interest ->
                        AssistChip(
                            onClick = {},
                            label = { Text(interest) }
                        )
                    }
                }
            }

            Divider()

            // Chat button
            Button(
                onClick = onChatClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("💬 开始对话")
            }
        }
    }
}
