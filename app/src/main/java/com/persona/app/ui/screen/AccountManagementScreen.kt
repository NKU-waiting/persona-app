package com.persona.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.persona.app.data.model.User
import kotlinx.coroutines.launch

/**
 * 账户管理界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountManagementScreen(
    currentUser: User?,
    allUsers: List<User>,
    onSwitchUser: (String) -> Unit,
    onCreateAccount: () -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("账户管理") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 当前账户
            item {
                Text(
                    text = "当前账户",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                if (currentUser != null) {
                    UserCard(
                        user = currentUser,
                        isCurrent = true,
                        onClick = { }
                    )
                } else {
                    Text("未登录", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // 其他账户
            if (allUsers.size > 1) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "其他账户",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(allUsers.filter { it.id != currentUser?.id }) { user ->
                    UserCard(
                        user = user,
                        isCurrent = false,
                        onClick = {
                            selectedUserId = user.id
                            showDialog = true
                        }
                    )
                }
            }

            // 添加账户按钮
            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCreateAccount,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ 创建新账户")
                }
            }

            // 说明文字
            item {
                Text(
                    text = "提示：每个账户的数据完全独立，切换账户后将看到不同的 Persona 和消息。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }

    // 切换账户确认对话框
    if (showDialog && selectedUserId != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("切换账户") },
            text = { Text("确定要切换到这个账户吗？当前的操作将被保存。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            onSwitchUser(selectedUserId!!)
                            showDialog = false
                        }
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 用户卡片
 */
@Composable
fun UserCard(
    user: User,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isCurrent, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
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
                    text = user.avatar,
                    style = MaterialTheme.typography.headlineMedium
                )

                // 用户信息
                Column {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (user.isGuest) "游客账户" else user.username,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 当前账户标记
            if (isCurrent) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "当前账户",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
