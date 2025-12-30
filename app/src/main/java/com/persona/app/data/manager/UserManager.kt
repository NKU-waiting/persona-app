package com.persona.app.data.manager

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.persona.app.data.local.UserDao
import com.persona.app.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

/**
 * 用户管理器
 * 负责用户认证、账户切换和用户状态管理
 */
class UserManager(
    private val context: Context,
    private val userDao: UserDao
) {
    private val dataStore = context.dataStore
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    init {
        // 启动时加载当前用户
        CoroutineScope(Dispatchers.IO).launch {
            loadCurrentUser()
        }
    }
    
    /**
     * 加载当前用户
     */
    private suspend fun loadCurrentUser() {
        val userId = dataStore.data.first()[CURRENT_USER_ID]
        if (userId != null) {
            val user = userDao.getUserById(userId)
            _currentUser.value = user
        } else {
            // 首次启动，检查是否有用户
            val userCount = userDao.getUserCount()
            if (userCount == 0) {
                // 创建默认游客账户
                loginAsGuest()
            }
        }
    }
    
    /**
     * 游客登录
     */
    suspend fun loginAsGuest(): User {
        val guestUser = User(
            id = "guest_${System.currentTimeMillis()}",
            username = "guest_${System.currentTimeMillis()}",
            displayName = "游客",
            avatar = "👤",
            isGuest = true
        )
        userDao.insertUser(guestUser)
        setCurrentUser(guestUser)
        return guestUser
    }
    
    /**
     * 注册新用户
     */
    suspend fun register(
        username: String,
        password: String,
        displayName: String
    ): Result<User> {
        return try {
            // 检查用户名是否存在
            val existing = userDao.getUserByUsername(username)
            if (existing != null) {
                return Result.failure(Exception("用户名已存在"))
            }
            
            // 创建新用户
            val user = User(
                username = username,
                displayName = displayName,
                passwordHash = hashPassword(password),
                isGuest = false
            )
            userDao.insertUser(user)
            setCurrentUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 用户登录
     */
    suspend fun login(username: String, password: String): Result<User> {
        return try {
            val user = userDao.getUserByUsername(username)
                ?: return Result.failure(Exception("用户不存在"))
            
            if (!verifyPassword(password, user.passwordHash)) {
                return Result.failure(Exception("密码错误"))
            }
            
            // 更新最后登录时间
            val updatedUser = user.copy(lastLoginAt = System.currentTimeMillis())
            userDao.updateUser(updatedUser)
            setCurrentUser(updatedUser)
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 登出
     */
    suspend fun logout() {
        dataStore.edit { it.remove(CURRENT_USER_ID) }
        _currentUser.value = null
    }
    
    /**
     * 切换用户
     */
    suspend fun switchUser(userId: String): Result<Unit> {
        return try {
            val user = userDao.getUserById(userId)
            if (user != null) {
                setCurrentUser(user)
                Result.success(Unit)
            } else {
                Result.failure(Exception("用户不存在"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 获取所有用户
     */
    fun getAllUsers() = userDao.getAllUsers()
    
    /**
     * 删除用户
     */
    suspend fun deleteUser(user: User): Result<Unit> {
        return try {
            // 不能删除当前用户
            if (user.id == _currentUser.value?.id) {
                return Result.failure(Exception("不能删除当前登录的用户"))
            }
            userDao.deleteUser(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 设置当前用户
     */
    private suspend fun setCurrentUser(user: User) {
        dataStore.edit { it[CURRENT_USER_ID] = user.id }
        _currentUser.value = user
        android.util.Log.d("UserManager", "当前用户切换到: ${user.displayName} (${user.id})")
    }
    
    /**
     * 简单的密码哈希（生产环境应使用更安全的方法如 BCrypt）
     */
    private fun hashPassword(password: String): String {
        return password.hashCode().toString()
    }
    
    /**
     * 验证密码
     */
    private fun verifyPassword(password: String, hash: String?): Boolean {
        if (hash == null) return false
        return hashPassword(password) == hash
    }
    
    companion object {
        private val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
    }
}
