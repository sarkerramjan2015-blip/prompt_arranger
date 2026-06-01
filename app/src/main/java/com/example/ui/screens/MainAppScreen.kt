package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.AppThemeMode
import com.example.data.Category
import com.example.data.Prompt
import com.example.data.PromptTemplate
import com.example.data.PromptTemplates
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.PromptViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Master Color Accents (light palette remains unchanged; dark mode gets brighter accents)
private val BrandPurpleLight = Color(0xFF5B35D5)
private val BrandAccentLight = Color(0xFF8B5CF6)
private val BrandPurpleDark = Color(0xFF8B5CF6)
private val BrandAccentDark = Color(0xFFC084FC)

val BrandPurple: Color
    @Composable
    get() = if (isDarkPalette()) BrandPurpleDark else BrandPurpleLight

val BrandAccent: Color
    @Composable
    get() = if (isDarkPalette()) BrandAccentDark else BrandAccentLight

val SecondaryTeal = Color(0xFF00A6A6)
val SyncedGreen = Color(0xFF22C55E)
val SyncingYellow = Color(0xFFF59E0B)
val OfflineOrange = Color(0xFFEF4444)

@Composable
private fun isDarkPalette(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

@Composable
fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "school" -> Icons.Default.Book
        "create", "edit" -> Icons.Default.Edit
        "code" -> Icons.Default.Code
        "work" -> Icons.Default.Build
        "campaign", "marketing" -> Icons.Default.Notifications
        "mail", "email" -> Icons.Default.Email
        "palette", "design" -> Icons.Default.Palette
        "search", "research" -> Icons.Default.Search
        "translate", "language" -> Icons.Default.Language
        "timer", "productivity" -> Icons.Default.Schedule
        "favorite", "personal" -> Icons.Default.Favorite
        else -> Icons.Default.List
    }
}

fun parseHexColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        BrandPurpleLight
    }
}

@Composable
fun ScaleInteractiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "ButtonScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: PromptViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val notificationMessage by viewModel.notificationMessage.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val googleUser by viewModel.googleUser.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Navigation and Entrance animation states
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(1800)
            showSplash = false
        }
    }

    LaunchedEffect(notificationMessage) {
        notificationMessage?.let {
            scope.launch {
                snackbarHostState.showSnackbar(it)
                viewModel.dismissToast()
            }
        }
    }

    BackHandler(enabled = !showSplash && googleUser != null && currentScreen != AppScreen.HOME) {
        viewModel.navigateBack()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    actionColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        },
        bottomBar = {
            if (!showSplash && googleUser != null && isMainBottomNavigationScreen(currentScreen)) {
                ModernBottomNav(
                    currentScreen = currentScreen,
                    onNavigate = { screen -> viewModel.navigateTo(screen) }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                showSplash -> {
                    SplashScreenView()
                }
                googleUser == null -> {
                    LoginView(
                        onLoginSuccess = { name, email ->
                            viewModel.logInUser(name, email)
                        },
                        onGuestLogin = {
                            viewModel.logInGuest()
                        }
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(220)) + slideInVertically(
                                initialOffsetY = { 30 },
                                animationSpec = tween(220)
                            )) togetherWith
                            (fadeOut(animationSpec = tween(150)))
                        },
                        label = "ScreenTransition"
                    ) { targetScreen ->
                        when (targetScreen) {
                            AppScreen.HOME -> DashboardScreen(viewModel)
                            AppScreen.FAVORITES -> FavoritesScreen(viewModel)
                            AppScreen.CATEGORIES -> CategoriesScreen(viewModel)
                            AppScreen.TEMPLATES -> TemplatesScreen(viewModel)
                            AppScreen.SETTINGS -> SettingsScreen(viewModel)
                            AppScreen.DETAILS -> DetailPromptScreen(viewModel)
                            AppScreen.CREATE -> CreateEditPromptScreen(viewModel, isEdit = false)
                            AppScreen.EDIT -> CreateEditPromptScreen(viewModel, isEdit = true)
                        }
                    }
                }
            }
        }
    }
}

private fun isMainBottomNavigationScreen(screen: AppScreen): Boolean {
    return screen == AppScreen.HOME ||
            screen == AppScreen.FAVORITES ||
            screen == AppScreen.CATEGORIES ||
            screen == AppScreen.TEMPLATES ||
            screen == AppScreen.SETTINGS
}
