package com.persona.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.persona.app.data.model.Persona
import com.persona.app.ui.screen.*
import com.persona.app.ui.viewmodel.PersonaViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Discover : Screen("discover")
    object MyPersona : Screen("my_persona")
    object CreatePersona : Screen("create_persona")
    object Chat : Screen("chat/{personaId}")
    object PersonaDetail : Screen("persona_detail/{personaId}")
    object AccountManagement : Screen("account_management")
    object Register : Screen("register")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: PersonaViewModel,
    userManager: com.persona.app.data.manager.UserManager,
    startDestination: String = Screen.Home.route
) {
    val currentUser by userManager.currentUser.collectAsState()
    val allUsers by userManager.getAllUsers().collectAsState(initial = emptyList())
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onPersonaClick = { persona ->
                    navController.navigate("persona_detail/${persona.id}")
                }
            )
        }
        
        composable(Screen.Discover.route) {
            DiscoverScreen(
                viewModel = viewModel,
                currentUserId = currentUser?.id ?: "default_user",
                onPersonaClick = { persona ->
                    navController.navigate("persona_detail/${persona.id}")
                }
            )
        }

        composable(Screen.MyPersona.route) {
            MyPersonaScreen(
                viewModel = viewModel,
                currentUser = currentUser,
                onCreateClick = {
                    navController.navigate(Screen.CreatePersona.route)
                },
                onChatClick = { persona ->
                    navController.navigate("chat/${persona.id}")
                },
                onGeneratePost = { persona ->
                    viewModel.generatePostContent(persona)
                },
                onAccountManagement = {
                    navController.navigate(Screen.AccountManagement.route)
                }
            )
        }
        
        composable(Screen.AccountManagement.route) {
            val coroutineScope = rememberCoroutineScope()
            AccountManagementScreen(
                currentUser = currentUser,
                allUsers = allUsers,
                onSwitchUser = { userId ->
                    coroutineScope.launch {
                        userManager.switchUser(userId)
                        navController.popBackStack()
                    }
                },
                onCreateAccount = {
                    navController.navigate(Screen.Register.route)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Register.route) {
            val coroutineScope = rememberCoroutineScope()
            RegisterScreen(
                onRegister = { username, password, displayName ->
                    coroutineScope.launch {
                        val result = userManager.register(username, password, displayName)
                        if (result.isSuccess) {
                            navController.popBackStack(Screen.AccountManagement.route, inclusive = false)
                        }
                    }
                    Result.success(Unit)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CreatePersona.route) {
            CreatePersonaScreen(
                viewModel = viewModel,
                currentUserId = currentUser?.id ?: "default_user",
                onPersonaCreated = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("chat/{personaId}") { backStackEntry ->
            val personaId = backStackEntry.arguments?.getString("personaId")
            
            if (personaId != null) {
                ChatScreen(
                    personaId = personaId,
                    viewModel = viewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable("persona_detail/{personaId}") { backStackEntry ->
            val personaId = backStackEntry.arguments?.getString("personaId")
            
            if (personaId != null) {
                PersonaDetailScreen(
                    personaId = personaId,
                    viewModel = viewModel,
                    onChatClick = { id ->
                        navController.navigate("chat/$id")
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
