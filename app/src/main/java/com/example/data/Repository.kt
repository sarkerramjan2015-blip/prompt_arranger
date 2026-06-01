package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UserProfile(
    val userId: String,
    val name: String,
    val email: String,
    val profileImageUrl: String,
    val isLoggedIn: Boolean = false
)

sealed class AppThemeMode {
    object System : AppThemeMode()
    object Light : AppThemeMode()
    object Dark : AppThemeMode()
}

class PromptRepository(private val context: Context) {
    private val db: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "prompt_nest_db"
        )
        .build()
    }

    private val promptDao by lazy { db.promptDao() }
    private val categoryDao by lazy { db.categoryDao() }

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    // Reactive local profile and storage states
    private val sharedPrefs = context.getSharedPreferences("prompt_auth_prefs", Context.MODE_PRIVATE)

    private val _isCloudConnectionOnline = MutableStateFlow(true)
    val isCloudConnectionOnline: StateFlow<Boolean> = _isCloudConnectionOnline.asStateFlow()

    private val _googleUser = MutableStateFlow<UserProfile?>(null)
    val googleUser: StateFlow<UserProfile?> = _googleUser.asStateFlow()

    private val _appThemeSettings = MutableStateFlow<AppThemeMode>(loadThemeMode())
    val appThemeSettings: StateFlow<AppThemeMode> = _appThemeSettings.asStateFlow()

    private val _showDemoPrompts = MutableStateFlow(sharedPrefs.getBoolean("show_demo_prompts", true))
    val showDemoPrompts: StateFlow<Boolean> = _showDemoPrompts.asStateFlow()

    init {
        // Load initial session
        val isGuest = sharedPrefs.getBoolean("is_guest", false)
        val hasProfileUser = sharedPrefs.getBoolean("has_profile_user", false)
        
        if (isGuest) {
            _googleUser.value = UserProfile(
                userId = "guest_user",
                name = "Guest User",
                email = "",
                profileImageUrl = "",
                isLoggedIn = true
            )
            _isCloudConnectionOnline.value = false
        } else if (hasProfileUser) {
            val savedName = sharedPrefs.getString("profile_name", "Prompt Arrange User") ?: ""
            val savedEmail = sharedPrefs.getString("profile_email", "user@example.com") ?: ""
            _googleUser.value = UserProfile(
                userId = sharedPrefs.getString("profile_user_id", "profile_user") ?: "profile_user",
                name = savedName,
                email = savedEmail,
                profileImageUrl = sharedPrefs.getString("profile_image_url", "") ?: "",
                isLoggedIn = true
            )
        }

        // Run pre-population in background
        repositoryScope.launch {
            prepopulateCategoriesIfNeeded()
            simulateSyncCoroutine()
        }
    }

    // Toggle local backup status indicator
    fun setCloudConnectionOnline(isOnline: Boolean) {
        _isCloudConnectionOnline.value = isOnline
        if (isOnline) {
            repositoryScope.launch {
                triggerManualSyncSyncing()
            }
        }
    }

    // Update User Profile (Login / Logout / Delete Account)
    fun loginWithProfile(profile: UserProfile) {
        sharedPrefs.edit()
            .putBoolean("has_profile_user", true)
            .putBoolean("is_guest", false)
            .putString("profile_user_id", profile.userId)
            .putString("profile_name", profile.name)
            .putString("profile_email", profile.email)
            .putString("profile_image_url", profile.profileImageUrl)
            .apply()
        _googleUser.value = profile
        setCloudConnectionOnline(true)
    }

    fun loginAsGuest() {
        sharedPrefs.edit()
            .putBoolean("is_guest", true)
            .putBoolean("has_profile_user", false)
            .apply()
        _googleUser.value = UserProfile(
            userId = "guest_user",
            name = "Guest User",
            email = "",
            profileImageUrl = "",
            isLoggedIn = true
        )
        setCloudConnectionOnline(false)
    }

    fun logout() {
        sharedPrefs.edit()
            .remove("has_profile_user")
            .remove("is_guest")
            .remove("profile_user_id")
            .remove("profile_name")
            .remove("profile_email")
            .remove("profile_image_url")
            .apply()
        _googleUser.value = null
    }

    fun deleteAccount() {
        sharedPrefs.edit()
            .remove("has_profile_user")
            .remove("is_guest")
            .remove("profile_user_id")
            .remove("profile_name")
            .remove("profile_email")
            .remove("profile_image_url")
            .apply()
        _googleUser.value = null
        repositoryScope.launch {
            // Clear all user prompts on account deletion
            withContext(Dispatchers.IO) {
                db.clearAllTables()
                prepopulateCategoriesIfNeeded()
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _appThemeSettings.value = mode
        sharedPrefs.edit()
            .putString("theme_mode", themeModeToPreference(mode))
            .apply()
    }

    fun hideDemoPrompts() {
        _showDemoPrompts.value = false
        sharedPrefs.edit()
            .putBoolean("show_demo_prompts", false)
            .apply()
    }

    private fun loadThemeMode(): AppThemeMode {
        return when (sharedPrefs.getString("theme_mode", "system")) {
            "light" -> AppThemeMode.Light
            "dark" -> AppThemeMode.Dark
            else -> AppThemeMode.System
        }
    }

    private fun themeModeToPreference(mode: AppThemeMode): String {
        return when (mode) {
            is AppThemeMode.Light -> "light"
            is AppThemeMode.Dark -> "dark"
            is AppThemeMode.System -> "system"
        }
    }

    // Live Flow Queries for UI
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val allPrompts: Flow<List<Prompt>> = googleUser.flatMapLatest { user ->
        if (user != null) promptDao.getAllPrompts(user.userId) else kotlinx.coroutines.flow.flowOf(emptyList())
    }
    
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val favoritePrompts: Flow<List<Prompt>> = googleUser.flatMapLatest { user ->
        if (user != null) promptDao.getFavoritePrompts(user.userId) else kotlinx.coroutines.flow.flowOf(emptyList())
    }
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun getPromptsByCategory(categoryName: String): Flow<List<Prompt>> {
        return googleUser.flatMapLatest { user ->
            if (user != null) promptDao.getPromptsByCategory(categoryName, user.userId) else kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }

    suspend fun getPromptById(id: Int): Prompt? = withContext(Dispatchers.IO) {
        val user = _googleUser.value ?: return@withContext null
        promptDao.getPromptById(id, user.userId)
    }

    // Write, update, & delete operations with local status simulation
    suspend fun savePrompt(prompt: Prompt): Int = withContext(Dispatchers.IO) {
        val user = _googleUser.value ?: return@withContext -1
        val currentSyncStatus = if (_isCloudConnectionOnline.value) "Syncing" else "Offline"
        val promptWithSync = prompt.copy(userId = user.userId, syncStatus = currentSyncStatus)
        val id = promptDao.insertPrompt(promptWithSync).toInt()

        if (currentSyncStatus == "Syncing") {
            repositoryScope.launch {
                delay(1200) // Realistic networks simulation
                val inserted = promptDao.getPromptById(id, user.userId)
                if (inserted != null && inserted.syncStatus == "Syncing") {
                    promptDao.updatePrompt(inserted.copy(syncStatus = "Synced"))
                }
            }
        }
        id
    }

    suspend fun updatePrompt(prompt: Prompt) = withContext(Dispatchers.IO) {
        val user = _googleUser.value ?: return@withContext
        val currentSyncStatus = if (_isCloudConnectionOnline.value) "Syncing" else "Offline"
        val updatedPrompt = prompt.copy(syncStatus = currentSyncStatus, updatedAt = System.currentTimeMillis())
        promptDao.updatePrompt(updatedPrompt)

        if (currentSyncStatus == "Syncing") {
            repositoryScope.launch {
                delay(1200)
                val refreshed = promptDao.getPromptById(updatedPrompt.id, user.userId)
                if (refreshed != null && refreshed.syncStatus == "Syncing") {
                    promptDao.updatePrompt(refreshed.copy(syncStatus = "Synced"))
                }
            }
        }
    }

    suspend fun deletePrompt(prompt: Prompt) = withContext(Dispatchers.IO) {
        promptDao.deletePrompt(prompt)
    }

    suspend fun deletePromptById(id: Int) = withContext(Dispatchers.IO) {
        val user = _googleUser.value ?: return@withContext
        promptDao.deletePromptById(id, user.userId)
    }

    // Toggle favorite helper
    suspend fun toggleFavorite(prompt: Prompt) = withContext(Dispatchers.IO) {
        val updated = prompt.copy(isFavorite = !prompt.isFavorite, updatedAt = System.currentTimeMillis())
        promptDao.updatePrompt(updated)
    }

    // Category Operations
    suspend fun addCategory(category: Category): Int = withContext(Dispatchers.IO) {
        categoryDao.insertCategory(category).toInt()
    }

    suspend fun updateCategory(category: Category) = withContext(Dispatchers.IO) {
        categoryDao.updateCategory(category)
    }

    suspend fun deleteCategory(category: Category) = withContext(Dispatchers.IO) {
        categoryDao.deleteCategory(category)
    }

    // Periodically resolve local pending statuses while the backup status is enabled.
    private suspend fun simulateSyncCoroutine() {
        while (true) {
            delay(5000)
            try {
                if (_isCloudConnectionOnline.value) {
                    triggerManualSyncSyncing()
                }
            } catch (e: Exception) {
                // Ignore errors to keep coroutine alive
            }
        }
    }

    private suspend fun triggerManualSyncSyncing() = withContext(Dispatchers.IO) {
        val user = _googleUser.value ?: return@withContext
        val promptsList = promptDao.getAllPrompts(user.userId).first()
        val offlinePrompts = promptsList.filter { it.syncStatus == "Offline" }
        for (prompt in offlinePrompts) {
            promptDao.updatePrompt(prompt.copy(syncStatus = "Syncing"))
            repositoryScope.launch {
                delay(1000)
                val refreshed = promptDao.getPromptById(prompt.id, user.userId)
                if (refreshed != null && refreshed.syncStatus == "Syncing") {
                    promptDao.updatePrompt(refreshed.copy(syncStatus = "Synced"))
                }
            }
        }
    }

    // Seeding Categories
    private suspend fun prepopulateCategoriesIfNeeded() {
        val count = categoryDao.getCategoryCount()
        if (count == 0) {
            val defaults = listOf(
                Category(name = "Study", iconName = "School", colorHex = "#9C27B0"),
                Category(name = "Content Writing", iconName = "Create", colorHex = "#E91E63"),
                Category(name = "Coding", iconName = "Code", colorHex = "#009688"),
                Category(name = "Business", iconName = "Work", colorHex = "#3F51B5"),
                Category(name = "Marketing", iconName = "Campaign", colorHex = "#FF9800"),
                Category(name = "Email", iconName = "Mail", colorHex = "#2196F3"),
                Category(name = "Design", iconName = "Palette", colorHex = "#4CAF50"),
                Category(name = "Research", iconName = "Search", colorHex = "#607D8B"),
                Category(name = "Language Learning", iconName = "Translate", colorHex = "#03A9F4"),
                Category(name = "Productivity", iconName = "Timer", colorHex = "#00BCD4"),
                Category(name = "Personal", iconName = "Favorite", colorHex = "#F44336"),
                Category(name = "Other", iconName = "Category", colorHex = "#795548")
            )
            for (cat in defaults) {
                categoryDao.insertCategory(cat)
            }
        }
    }
}
