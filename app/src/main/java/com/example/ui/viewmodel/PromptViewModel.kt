package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppThemeMode
import com.example.data.Category
import com.example.data.Prompt
import com.example.data.PromptRepository
import com.example.data.PromptTemplate
import com.example.data.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME, FAVORITES, CATEGORIES, TEMPLATES, SETTINGS, DETAILS, CREATE, EDIT
}

class PromptViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PromptRepository(application)
    private var backgroundLogoutJob: Job? = null

    // Current screen & Navigation history
    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val screenHistory = mutableListOf<AppScreen>()

    // Current selected prompt for Detail / Edit view
    private val _selectedPrompt = MutableStateFlow<Prompt?>(null)
    val selectedPrompt: StateFlow<Prompt?> = _selectedPrompt.asStateFlow()

    // Local profile and backup status
    val isOnline: StateFlow<Boolean> = repository.isCloudConnectionOnline
    val googleUser: StateFlow<UserProfile?> = repository.googleUser
    val themeMode: StateFlow<AppThemeMode> = repository.appThemeSettings
    val showDemoPrompts: StateFlow<Boolean> = repository.showDemoPrompts

    // Toast/Snackbar Notification Controller
    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    // Base Database flows
    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPrompts: StateFlow<List<Prompt>> = repository.allPrompts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtering inputs
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    // Combined filtered prompts
    val filteredPrompts: StateFlow<List<Prompt>> = combine(
        allPrompts,
        _searchQuery,
        _selectedCategoryFilter
    ) { prompts, query, categoryFilter ->
        prompts.filter { prompt ->
            val matchesCategory = categoryFilter == null || prompt.categoryName.equals(categoryFilter, ignoreCase = true)
            val matchesQuery = query.isEmpty() || 
                prompt.title.contains(query, ignoreCase = true) ||
                prompt.content.contains(query, ignoreCase = true) ||
                prompt.aiTool.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Creation / Edit Form State
    val formTitle = MutableStateFlow("")
    val formContent = MutableStateFlow("")
    val formCategoryName = MutableStateFlow("Study")
    val formAiTool = MutableStateFlow("ChatGPT")
    val formIsFavorite = MutableStateFlow(false)

    // New Category Dialog Inputs
    val newCategoryName = MutableStateFlow("")
    val newCategoryIcon = MutableStateFlow("School")
    val newCategoryColor = MutableStateFlow("#9C27B0")

    fun showToast(message: String) {
        _notificationMessage.value = message
    }

    fun dismissToast() {
        _notificationMessage.value = null
    }

    // Navigation logic
    fun navigateTo(screen: AppScreen, selectPrompt: Prompt? = null) {
        if (selectPrompt != null) {
            _selectedPrompt.value = selectPrompt
        }
        screenHistory.add(_currentScreen.value)
        _currentScreen.value = screen

        // Log actions for detail visualization
        if (screen == AppScreen.CREATE) {
            resetForm()
        } else if (screen == AppScreen.EDIT && selectPrompt != null) {
            populateForm(selectPrompt)
        }
    }

    fun navigateBack() {
        if (screenHistory.isNotEmpty()) {
            val last = screenHistory.removeAt(screenHistory.size - 1)
            _currentScreen.value = last
        } else {
            _currentScreen.value = AppScreen.HOME
        }
    }

    // Forms Handlers
    private fun resetForm() {
        formTitle.value = ""
        formContent.value = ""
        formCategoryName.value = categories.value.firstOrNull()?.name ?: "Study"
        formAiTool.value = "ChatGPT"
        formIsFavorite.value = false
    }

    private fun populateForm(prompt: Prompt) {
        formTitle.value = prompt.title
        formContent.value = prompt.content
        formCategoryName.value = prompt.categoryName
        formAiTool.value = prompt.aiTool
        formIsFavorite.value = prompt.isFavorite
    }

    fun selectCategoryFilter(categoryName: String?) {
        _selectedCategoryFilter.value = categoryName
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Local backup status controls
    fun toggleConnection() {
        val nextMode = !isOnline.value
        repository.setCloudConnectionOnline(nextMode)
        showToast(if (nextMode) "Local backup status active." else "Offline mode activated.")
    }

    fun changeThemeMode(mode: AppThemeMode) {
        repository.setThemeMode(mode)
    }

    fun removeDemoPrompts() {
        repository.hideDemoPrompts()
        showToast("Demo prompts removed from dashboard.")
    }

    // Local profile sign-in
    fun logInUser(name: String, email: String) {
        viewModelScope.launch {
            repository.loginWithProfile(
                UserProfile(
                    userId = "usr_${System.currentTimeMillis()}",
                    name = name,
                    email = email,
                    profileImageUrl = "",
                    isLoggedIn = true
                )
            )
            showToast("Welcome, $name!")
            navigateTo(AppScreen.HOME)
        }
    }

    fun logInGuest() {
        repository.loginAsGuest()
        showToast("Continuing as Guest.")
        navigateTo(AppScreen.HOME)
    }

    fun logOut() {
        repository.logout()
        clearSessionState()
        showToast("Logged out successfully.")
    }

    fun logOutWhenAppLeaves() {
        if (googleUser.value == null) return
        repository.logout()
        clearSessionState()
        dismissToast()
    }

    fun scheduleAutoLogoutWhenBackgrounded() {
        if (googleUser.value == null) return
        backgroundLogoutJob?.cancel()
        backgroundLogoutJob = viewModelScope.launch {
            delay(AUTO_LOGOUT_DELAY_MS)
            logOutWhenAppLeaves()
        }
    }

    fun cancelAutoLogout() {
        backgroundLogoutJob?.cancel()
        backgroundLogoutJob = null
    }

    fun deleteUserAccount() {
        repository.deleteAccount()
        clearSessionState()
        showToast("Account and data deleted permanently.")
    }

    private fun clearSessionState() {
        screenHistory.clear()
        _selectedPrompt.value = null
        _currentScreen.value = AppScreen.HOME
        _searchQuery.value = ""
        _selectedCategoryFilter.value = null
        resetForm()
    }

    // Prompt Operations
    fun savePrompt() {
        if (formTitle.value.isBlank()) {
            showToast("Title cannot be empty")
            return
        }
        if (formContent.value.isBlank()) {
            showToast("Prompt content cannot be empty")
            return
        }

        viewModelScope.launch {
            val user = googleUser.value
            val currentUserId = user?.userId ?: "guest"
            val prompt = Prompt(
                userId = currentUserId,
                title = formTitle.value.trim(),
                content = formContent.value.trim(),
                categoryName = formCategoryName.value,
                tagsString = "",
                notes = "",
                aiTool = formAiTool.value,
                isFavorite = formIsFavorite.value,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.savePrompt(prompt)
            showToast("Prompt stored securely!")
            navigateBack()
        }
    }

    fun updatePrompt() {
        val existing = _selectedPrompt.value ?: return
        if (formTitle.value.isBlank()) {
            showToast("Title cannot be empty")
            return
        }
        if (formContent.value.isBlank()) {
            showToast("Prompt content cannot be empty")
            return
        }

        viewModelScope.launch {
            val updated = existing.copy(
                title = formTitle.value.trim(),
                content = formContent.value.trim(),
                categoryName = formCategoryName.value,
                tagsString = "",
                notes = "",
                aiTool = formAiTool.value,
                isFavorite = formIsFavorite.value,
                updatedAt = System.currentTimeMillis()
            )
            repository.updatePrompt(updated)
            _selectedPrompt.value = updated // Update currently inspected prompt
            showToast("Prompt modified successfully!")
            navigateBack()
        }
    }

    fun deletePrompt(prompt: Prompt) {
        viewModelScope.launch {
            repository.deletePrompt(prompt)
            showToast("Prompt removed from library.")
            if (_selectedPrompt.value?.id == prompt.id) {
                _selectedPrompt.value = null
            }
            navigateBack()
        }
    }

    fun toggleFavorite(prompt: Prompt) {
        viewModelScope.launch {
            repository.toggleFavorite(prompt)
            // Sync selected details view state if inspecting
            val select = _selectedPrompt.value
            if (select != null && select.id == prompt.id) {
                _selectedPrompt.value = select.copy(isFavorite = !select.isFavorite)
            }
            showToast(if (!prompt.isFavorite) "Added to Favorites" else "Removed from Favorites")
        }
    }

    // Import Prompt Template
    fun importTemplate(template: PromptTemplate) {
        viewModelScope.launch {
            val user = googleUser.value
            val currentUserId = user?.userId ?: "guest"
            val prompt = Prompt(
                userId = currentUserId,
                title = template.title,
                content = template.promptContent,
                categoryName = template.category,
                tagsString = "",
                notes = "",
                aiTool = template.aiTool,
                isFavorite = false,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.savePrompt(prompt)
            showToast("Imported '${template.title}' to your Library!")
        }
    }

    // Custom categories CRUD
    fun createCustomCategory() {
        val name = newCategoryName.value.trim()
        if (name.isBlank()) {
            showToast("Category name cannot be empty")
            return
        }
        viewModelScope.launch {
            val cat = Category(
                name = name,
                iconName = newCategoryIcon.value,
                colorHex = newCategoryColor.value,
                isCustom = true
            )
            repository.addCategory(cat)
            showToast("Category '$name' created!")
            newCategoryName.value = "" // Reset
        }
    }

    fun deleteCategory(category: Category) {
        if (!category.isCustom) {
            showToast("Default categories cannot be deleted")
            return
        }
        viewModelScope.launch {
            repository.deleteCategory(category)
            showToast("Category '${category.name}' removed.")
        }
    }

    companion object {
        private const val AUTO_LOGOUT_DELAY_MS = 5 * 60 * 1000L
    }
}
