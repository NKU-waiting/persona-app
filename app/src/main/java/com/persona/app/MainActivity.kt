package com.persona.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.persona.app.data.local.PersonaDatabase
import com.persona.app.data.repository.PersonaRepository
import com.persona.app.ui.navigation.NavGraph
import com.persona.app.ui.navigation.Screen
import com.persona.app.ui.theme.PersonaAppTheme
import com.persona.app.ui.viewmodel.PersonaViewModel
import com.persona.app.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 获取 UserManager
        val app = application as PersonaApplication
        val userManager = app.userManager

        setContent {
            PersonaAppTheme {
                // 监听当前用户变化
                val currentUser by userManager.currentUser.collectAsState()
                val userId = currentUser?.id ?: "default_user"
                
                android.util.Log.d("MainActivity", "当前用户: $userId")
                
                // 使用 key 参数强制在用户切换时重新组合整个内容
                androidx.compose.runtime.key(userId) {
                    MainContent(userId = userId, userManager = userManager)
                }
            }
        }
    }
    
    @Composable
    private fun MainContent(
        userId: String,
        userManager: com.persona.app.data.manager.UserManager
    ) {
        // 根据当前用户创建 ViewModel
        val viewModel = remember(userId) {
            android.util.Log.d("MainActivity", "创建 ViewModel for user: $userId")
            val userDatabase = PersonaDatabase.getDatabase(applicationContext, userId)
            val sharedDatabase = PersonaDatabase.getSharedDatabase(applicationContext)
            
            // 测试：验证共享数据库
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val testPersonas = sharedDatabase.personaDao().getAllPersonas()
                    testPersonas.collect { personas ->
                        android.util.Log.d("MainActivity", "【测试】共享数据库有 ${personas.size} 个 Persona")
                        personas.filter { it.isMyPersona }.forEach {
                            android.util.Log.d("MainActivity", "【测试】用户创建的: ${it.name} (userId: ${it.userId})")
                        }
                        throw CancellationException("测试完成")
                    }
                } catch (e: CancellationException) {
                    // 正常结束
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "【测试】读取共享数据库失败", e)
                }
            }
            
            val repository = PersonaRepository(
                userDatabase.personaDao(),
                sharedDatabase.personaDao()
            )
            val factory = ViewModelFactory(repository)
            ViewModelProvider(this, factory)["PersonaViewModel_$userId", PersonaViewModel::class.java]
        }
        
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        Scaffold(
            bottomBar = {
                if (currentRoute in listOf(Screen.Home.route, Screen.Discover.route, Screen.MyPersona.route)) {
                    NavigationBar {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Home, contentDescription = "广场") },
                            label = { Text("广场") },
                            selected = currentRoute == Screen.Home.route,
                            onClick = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Search, contentDescription = "发现") },
                            label = { Text("发现") },
                            selected = currentRoute == Screen.Discover.route,
                            onClick = {
                                navController.navigate(Screen.Discover.route) {
                                    popUpTo(Screen.Home.route)
                                }
                            }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Person, contentDescription = "我的") },
                            label = { Text("我的") },
                            selected = currentRoute == Screen.MyPersona.route,
                            onClick = {
                                navController.navigate(Screen.MyPersona.route) {
                                    popUpTo(Screen.Home.route)
                                }
                            }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                NavGraph(
                    navController = navController,
                    viewModel = viewModel,
                    userManager = userManager,
                    startDestination = Screen.Home.route
                )
            }
        }
    }
}
