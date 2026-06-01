package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Prompt
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.PromptViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private enum class PromptViewMode {
    GRID, LIST
}

// 4. HOME DASHBOARD SCREEN
@Composable
fun DashboardScreen(viewModel: PromptViewModel) {
    val prompts by viewModel.filteredPrompts.collectAsStateWithLifecycle()
    val allPrompts by viewModel.allPrompts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val userProfile by viewModel.googleUser.collectAsStateWithLifecycle()
    val showDemoPrompts by viewModel.showDemoPrompts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var promptViewMode by remember { mutableStateOf(PromptViewMode.GRID) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .appGradientBackground()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            var topSectionVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { topSectionVisible = true }

            AnimatedVisibility(
                visible = topSectionVisible,
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { -it / 2 }
            ) {
                val titleShine by rememberInfiniteTransition(label = "TitleShine").animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 2_400, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "TitleShineProgress"
                )
                val shineStart = -220f + (titleShine * 520f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Prompt Arrange",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.8).sp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            BrandPurple,
                                            Color.White.copy(alpha = 0.92f),
                                            MaterialTheme.colorScheme.primary,
                                            BrandAccent
                                        ),
                                        start = Offset(shineStart, 0f),
                                        end = Offset(shineStart + 260f, 70f)
                                    )
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = PromptArrangeSlogan,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f),
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            var profileImageFailed by remember(userProfile?.profileImageUrl) { mutableStateOf(false) }
                            val profileImageUrl = userProfile?.profileImageUrl.orEmpty()
                            val initials = userProfile?.name?.let { name ->
                                val parts = name.trim().split(" ")
                                if (parts.size >= 2) {
                                    "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
                                } else {
                                    parts[0].take(2).uppercase()
                                }
                            } ?: "Me"

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { viewModel.navigateTo(AppScreen.SETTINGS) }
                                    .background(
                                        Brush.linearGradient(
                                            listOf(BrandPurple.copy(alpha = 0.3f), BrandPurple.copy(alpha = 0.1f))
                                        )
                                    )
                                    .border(1.5.dp, BrandPurple.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profileImageUrl.isNotBlank() && !profileImageFailed) {
                                    AsyncImage(
                                        model = profileImageUrl,
                                        contentDescription = "Open account dashboard",
                                        contentScale = ContentScale.Crop,
                                        onError = { profileImageFailed = true },
                                        onSuccess = { profileImageFailed = false },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Text(
                                        text = initials,
                                        color = BrandPurple,
                                        fontWeight = FontWeight.Black,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real-time animated Search bar
            AnimatedSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) }
            )

            // Compact dashboard essentials
            DashboardEssentialsStrip(
                totalCount = allPrompts.size,
                favoritesCount = allPrompts.count { it.isFavorite },
                categoryCount = categories.size
            )

            // Premium Redesigned Categories Workspace section with entry animation
            var entranceVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(120)
                entranceVisible = true
            }

            AnimatedVisibility(
                visible = entranceVisible,
                enter = slideInVertically(
                    initialOffsetY = { 40 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = tween(500)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Premium Header Area with metadata
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(BrandPurple, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Categories Workspace",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        
                        Text(
                            text = "${categories.size} FOLDERS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = BrandPurple.copy(alpha = 0.8f),
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }

                    val categoryScrollState = rememberScrollState()
                    val categoryInteractionSource = remember { MutableInteractionSource() }
                    val isCategoryDragged by categoryInteractionSource.collectIsDraggedAsState()
                    var isCategoryIdle by remember { mutableStateOf(true) }

                    LaunchedEffect(isCategoryDragged) {
                        if (isCategoryDragged) {
                            isCategoryIdle = false
                        } else {
                            delay(2_000)
                            isCategoryIdle = true
                        }
                    }

                    val canAutoScrollCategories = isCategoryIdle && !isCategoryDragged
                    LaunchedEffect(categories.size, canAutoScrollCategories) {
                        if (!canAutoScrollCategories) return@LaunchedEffect

                        while (isActive) {
                            val maxScroll = categoryScrollState.maxValue
                            if (maxScroll <= 0) {
                                delay(600)
                                continue
                            }

                            val nextScroll = (categoryScrollState.value + 28).coerceAtMost(maxScroll)
                            categoryScrollState.animateScrollTo(
                                value = nextScroll,
                                animationSpec = tween(durationMillis = 850, easing = LinearEasing)
                            )

                            if (nextScroll >= maxScroll) {
                                delay(700)
                                categoryScrollState.animateScrollTo(
                                    value = 0,
                                    animationSpec = tween(durationMillis = 900, easing = LinearEasing)
                                )
                            } else {
                                delay(180)
                            }
                        }
                    }

                    val shineTransition = rememberInfiniteTransition(label = "CategoryShine")
                    val shineProgress by shineTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 2_800, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "CategoryShineProgress"
                    )

                    // Standard scrollable premium Categories Ribbon
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 4.dp)
                            .pauseMarqueeOnTouch(categoryInteractionSource)
                            .drawWithContent {
                                drawContent()
                                val sweepWidth = size.width * 0.36f
                                val startX = -sweepWidth + (size.width + sweepWidth * 2f) * shineProgress
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.16f),
                                            Color.Transparent
                                        ),
                                        start = Offset(startX, 0f),
                                        end = Offset(startX + sweepWidth, size.height)
                                    )
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(categoryScrollState)
                                .testTag("categories_marquee_row"),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(8.dp))

                            val isAllSelected = selectedFilter == null
                            PremiumPromptChip(
                                text = "ALL",
                                isSelected = isAllSelected,
                                icon = Icons.Default.Layers,
                                onClick = {
                                    viewModel.selectCategoryFilter(null)
                                }
                            )

                            for (currentItem in categories) {
                                val isSelected = selectedFilter?.equals(currentItem.name, ignoreCase = true) == true
                                PremiumPromptChip(
                                    text = currentItem.name.uppercase(),
                                    isSelected = isSelected,
                                    icon = getCategoryIcon(currentItem.iconName),
                                    onClick = {
                                        viewModel.selectCategoryFilter(currentItem.name)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val visiblePromptCount = when {
                allPrompts.isEmpty() && showDemoPrompts -> DemoPrompts.size
                allPrompts.isEmpty() -> 0
                else -> prompts.size
            }

            PromptSectionHeader(
                itemCount = visiblePromptCount,
                selectedMode = promptViewMode,
                onModeSelected = { promptViewMode = it }
            )

            // Prompts grid/list workspace
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (promptViewMode == PromptViewMode.GRID) 2 else 1),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (allPrompts.isEmpty() && showDemoPrompts) {
                    items(DemoPrompts, key = { it.id }) { prompt ->
                        PremiumGridPromptCard(
                            prompt = prompt,
                            viewMode = promptViewMode,
                            onOpen = { viewModel.navigateTo(AppScreen.DETAILS, prompt) },
                            onCopy = {
                                val pb = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                pb.setPrimaryClip(android.content.ClipData.newPlainText("AI Prompt", prompt.content))
                                viewModel.showToast("Prompt copied")
                            },
                            onShare = {
                                shareTextSafely(
                                    context = context,
                                    chooserTitle = "Share Prompt",
                                    text = "${prompt.title}\n\n${prompt.content}\n\nShared from Prompt Arrange.",
                                    onNoShareApp = { viewModel.showToast("No app found to share this prompt.") }
                                )
                            }
                        )
                    }
                } else if (allPrompts.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateView(
                            title = "No prompts yet",
                            message = "Your dashboard is clean. Create your first prompt to start building your library.",
                            actionText = "Create Prompt",
                            onAction = { viewModel.navigateTo(AppScreen.CREATE) }
                        )
                    }
                } else if (prompts.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateView(
                            title = "No prompts found",
                            message = "Try clearing your search or category filter.",
                            actionText = "Clear Filters",
                            onAction = {
                                viewModel.selectCategoryFilter(null)
                                viewModel.updateSearchQuery("")
                            }
                        )
                    }
                } else {
                    items(prompts, key = { it.id }) { prompt ->
                        PremiumGridPromptCard(
                            prompt = prompt,
                            viewMode = promptViewMode,
                            onOpen = { viewModel.navigateTo(AppScreen.DETAILS, prompt) },
                            onCopy = {
                                val pb = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                pb.setPrimaryClip(android.content.ClipData.newPlainText("AI Prompt", prompt.content))
                                viewModel.showToast("Prompt copied")
                            },
                            onShare = {
                                shareTextSafely(
                                    context = context,
                                    chooserTitle = "Share Prompt",
                                    text = "${prompt.title}\n\n${prompt.content}\n\nShared from Prompt Arrange.",
                                    onNoShareApp = { viewModel.showToast("No app found to share this prompt.") }
                                )
                            }
                        )
                    }
                }
            }
        }

        // Floating dynamic FAB
        val cornerRadius = 24f

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(48.dp)
                .graphicsLayer {
                    shape = RoundedCornerShape(cornerRadius.dp)
                    clip = true
                }
                .background(BrandPurple)
                .clickable { viewModel.navigateTo(AppScreen.CREATE) }
                .testTag("create_prompt_fab"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
            )
            Icon(
                Icons.Default.Add,
                contentDescription = "Add prompt icon",
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun PromptSectionHeader(
    itemCount: Int,
    selectedMode: PromptViewMode,
    onModeSelected: (PromptViewMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Your Prompts",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$itemCount ${if (itemCount == 1) "item" else "items"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PromptViewModeButton(
                selected = selectedMode == PromptViewMode.GRID,
                icon = Icons.Default.GridView,
                contentDescription = "Grid view",
                onClick = { onModeSelected(PromptViewMode.GRID) }
            )
            PromptViewModeButton(
                selected = selectedMode == PromptViewMode.LIST,
                icon = Icons.Default.ViewList,
                contentDescription = "List view",
                onClick = { onModeSelected(PromptViewMode.LIST) }
            )
        }
    }
}

@Composable
private fun PromptViewModeButton(
    selected: Boolean,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) BrandPurple.copy(alpha = 0.14f) else Color.Transparent,
        label = "PromptModeBg"
    )
    val tintColor by animateColorAsState(
        targetValue = if (selected) BrandPurple else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        label = "PromptModeTint"
    )

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(backgroundColor)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tintColor,
            modifier = Modifier.size(22.dp)
        )
    }
}

// Compact dashboard essentials
@Composable
fun DashboardEssentialsStrip(
    totalCount: Int,
    favoritesCount: Int,
    categoryCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EssentialMetricPill(
            value = totalCount.toString(),
            label = "Prompts",
            icon = Icons.Outlined.Folder,
            color = BrandPurple,
            modifier = Modifier.weight(1f)
        )
        EssentialMetricPill(
            value = favoritesCount.toString(),
            label = "Favorites",
            icon = Icons.Outlined.Favorite,
            color = OfflineOrange,
            modifier = Modifier.weight(1f)
        )
        EssentialMetricPill(
            value = categoryCount.toString(),
            label = "Folders",
            icon = Icons.Outlined.Category,
            color = SecondaryTeal,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun EssentialMetricPill(
    value: String,
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .then(modifier)
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
            .border(1.dp, color.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(color.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(13.dp))
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Animated search bar component
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimatedSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderBrush = if (isFocused || query.isNotEmpty()) {
        Brush.linearGradient(
            colors = listOf(BrandPurple, BrandAccent, BrandPurple)
        )
    } else {
        Brush.linearGradient(listOf(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)))
    }

    val shadowElevation by animateDpAsState(
        targetValue = if (isFocused || query.isNotEmpty()) 4.dp else 1.dp,
        animationSpec = spring(),
        label = "SearchShadow"
    )
    val placeholderShine by rememberInfiniteTransition(label = "SearchPlaceholderShine").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SearchPlaceholderProgress"
    )
    val placeholderStart = -180f + placeholderShine * 420f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp)
            .height(38.dp)
            .shadow(shadowElevation, RoundedCornerShape(16.dp), spotColor = BrandPurple)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused || query.isNotEmpty()) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .testTag("search_bar_input"),
            textStyle = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp
            ),
            cursorBrush = SolidColor(BrandPurple),
            interactionSource = interactionSource,
            singleLine = true,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 13.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = if (isFocused) BrandPurple else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search prompts and folders...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f),
                                            BrandAccent.copy(alpha = 0.62f),
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
                                        ),
                                        start = Offset(placeholderStart, 0f),
                                        end = Offset(placeholderStart + 160f, 36f)
                                    )
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        innerTextField()
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier
                                .size(22.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(Icons.Default.Clear, "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
        )
    }
}

// Premium Aesthetic Redesigned Prompt Custom Chip
@Composable
fun PremiumPromptChip(
    text: String,
    isSelected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 1. Subtle tactile scale responsiveness on press
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "PremiumChipScale"
    )

    // 2. High-aesthetic linear gradients for background
    val containerBgBrush = if (isSelected) {
        Brush.linearGradient(
            colors = listOf(BrandPurple, BrandAccent)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
            )
        )
    }

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(300),
        label = "PremiumChipContent"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) BrandPurple else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        animationSpec = tween(300),
        label = "PremiumChipBorder"
    )
    val selectedGlowColor = BrandPurple.copy(alpha = 0.35f)

    Box(
        modifier = Modifier
            .scale(scale)
            .height(34.dp)
            .clip(RoundedCornerShape(24.dp)) // Bold Premium Pill Shape
            .drawBehind {
                // 4. Soft glowing focus ring behind active selections
                if (isSelected) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(selectedGlowColor, Color.Transparent),
                            radius = if (size.width.isFinite() && size.width > 0f) size.width * 0.75f else 1f,
                            center = center
                        ),
                        alpha = 0.9f
                    )
                }
            }
            .background(containerBgBrush)
            .border(1.2.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Custom indication handled inside or default ripple bypassed for tactile feel
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = contentColor,
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer {
                            // Scale up selected icons slightly for accent representation
                            val selectedIconScale = if (isSelected) 1.15f else 1.0f
                            scaleX = selectedIconScale
                            scaleY = selectedIconScale
                        }
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.35.sp
                ),
                color = contentColor
            )
        }
    }
}

private fun Modifier.pauseMarqueeOnTouch(interactionSource: MutableInteractionSource): Modifier =
    pointerInput(interactionSource) {
        awaitPointerEventScope {
            while (true) {
                awaitFirstDown(requireUnconsumed = false)
                val dragInteraction = DragInteraction.Start()
                interactionSource.tryEmit(dragInteraction)

                try {
                    do {
                        val event = awaitPointerEvent()
                    } while (event.changes.any { it.pressed })
                    interactionSource.tryEmit(DragInteraction.Stop(dragInteraction))
                } catch (throwable: Throwable) {
                    interactionSource.tryEmit(DragInteraction.Cancel(dragInteraction))
                    throw throwable
                }
            }
        }
    }

// 4 high-aesthetic, UI-only starter prompts when database is empty
val DemoPrompts = listOf(
    Prompt(
        id = -9991,
        userId = "demo",
        title = "YouTube Script Generator",
        content = "Act as a professional YouTube scriptwriter. Write a complete video script about [topic] with a strong hook, intro, main points, and conclusion.",
        categoryName = "Content",
        aiTool = "Claude"
    ),
    Prompt(
        id = -9992,
        userId = "demo",
        title = "Study Notes Maker",
        content = "Create clear beginner-friendly study notes from the following topic. Include key points, examples, and a short summary.",
        categoryName = "Study",
        aiTool = "Gemini"
    ),
    Prompt(
        id = -9993,
        userId = "demo",
        title = "Code Debug Helper",
        content = "Act as a senior software engineer. Find the bug in this code, explain the issue simply, and provide a clean fixed version.",
        categoryName = "Coding",
        aiTool = "ChatGPT"
    ),
    Prompt(
        id = -9994,
        userId = "demo",
        title = "Social Media Caption",
        content = "Write 10 catchy social media captions for [topic]. Make them short, engaging, and suitable for Instagram or Facebook.",
        categoryName = "Marketing",
        aiTool = "Generic"
    )
)

// Fixed-size prompt card for both grid and list modes
@Composable
private fun PremiumGridPromptCard(
    prompt: Prompt,
    viewMode: PromptViewMode,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 1. Tactile press reaction
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "GridCardScale"
    )

    val isGrid = viewMode == PromptViewMode.GRID
    val cardHeight = if (isGrid) 258.dp else 224.dp
    val titleMaxLines = if (isGrid) 1 else 2
    val previewMaxLines = if (isGrid) 3 else 3
    val copyBackground = Color(0xFFFFF4C7)
    val copyBorder = Color(0xFFE8C84F)
    val copyContent = Color(0xFF8A6312)

    Box(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
            .border(
                1.dp,
                if (prompt.id < 0) BrandPurple.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpen
            )
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (prompt.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite status",
                        tint = if (prompt.isFavorite) OfflineOrange else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                        modifier = Modifier
                            .size(if (isGrid) 25.dp else 28.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(
                        text = prompt.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = if (isGrid) 15.sp else 17.sp
                        ),
                        maxLines = titleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Prompt options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF8D8).copy(alpha = 0.72f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = prompt.categoryName,
                        fontSize = if (isGrid) 10.5.sp else 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = copyContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (prompt.id < 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandPurple.copy(alpha = 0.12f))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "STARTER",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = prompt.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = if (isGrid) 13.sp else 14.sp,
                    lineHeight = if (isGrid) 20.sp else 21.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                maxLines = previewMaxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(copyBackground.copy(alpha = 0.82f))
                    .border(1.dp, copyBorder, RoundedCornerShape(12.dp))
                    .clickable { onCopy() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy Prompt",
                    tint = copyContent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Copy prompt",
                    color = copyContent,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Prompt date",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = formatPromptDate(prompt.updatedAt),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Prompt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpen,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Open Prompt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatPromptDate(timestamp: Long): String {
    return SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
}
