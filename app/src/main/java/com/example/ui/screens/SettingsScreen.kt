package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.AppThemeMode
import com.example.data.Category
import com.example.data.Prompt
import com.example.data.PromptTemplate
import com.example.data.PromptTemplates
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.PromptViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 8. SETTINGS SCREEN
@Composable
fun SettingsScreen(viewModel: PromptViewModel) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val userProfile by viewModel.googleUser.collectAsStateWithLifecycle()
    val selectTheme by viewModel.themeMode.collectAsStateWithLifecycle()

    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showSuggestionDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }
    var userRating by remember { mutableStateOf(5) }
    var suggestionName by remember { mutableStateOf("") }
    var suggestionMessage by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .appGradientBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Account Dashboard",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Profile, privacy and styling adjustments",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // User identity Profile banner
            userProfile?.let { user ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandPurple.copy(alpha = 0.06f), shape = RoundedCornerShape(24.dp))
                        .border(1.dp, BrandPurple.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(BrandPurple.copy(alpha = 0.14f))
                                .border(1.5.dp, BrandPurple.copy(alpha = 0.32f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profileInitials(user.name),
                                color = BrandPurple,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = user.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(text = user.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BrandPurple.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "Local Profile Active", fontSize = 10.sp, color = BrandPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(title = "Local Backup Status")
            Spacer(modifier = Modifier.height(6.dp))
            
            // Local backup status switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(BrandPurple.copy(alpha = 0.08f), shape = RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = if (isOnline) Icons.Default.Verified else Icons.Default.Lock, contentDescription = "local backup status", tint = BrandPurple, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Local backup status", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            text = if (isOnline) "Saved prompts are marked protected" else "Running in offline-only mode",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
                Switch(
                    checked = isOnline,
                    onCheckedChange = { viewModel.toggleConnection() },
                    colors = SwitchDefaults.colors(checkedThumbColor = BrandPurple, checkedTrackColor = BrandPurple.copy(alpha = 0.3f))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(title = "Visual Appearance")
            Spacer(modifier = Modifier.height(6.dp))

            // Appearance theme sliders
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    Triple(AppThemeMode.System, "System", Icons.Default.BrightnessAuto),
                    Triple(AppThemeMode.Light, "Light", Icons.Default.LightMode),
                    Triple(AppThemeMode.Dark, "Dark", Icons.Default.DarkMode)
                )

                for ((mode, name, icon) in modes) {
                    val isSelected = selectTheme == mode
                    val layoutBg by animateColorAsState(
                        targetValue = if (isSelected) BrandPurple.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                        label = "LayoutBg"
                    )
                    val tintColor by animateColorAsState(
                        targetValue = if (isSelected) BrandPurple else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        label = "TintColor"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(layoutBg, shape = RoundedCornerShape(16.dp))
                            .border(1.dp, if (isSelected) BrandPurple else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                            .clickable { viewModel.changeThemeMode(mode) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = icon, contentDescription = name, tint = tintColor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = name, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = tintColor)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(title = "Rating & Feedback")
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            ) {
                SettingTile(
                    title = "Send Workspace Feedback",
                    sub = "Rate Prompt Arrange application interface",
                    icon = Icons.Default.StarHalf,
                    onClick = { showFeedbackDialog = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SettingTile(
                    title = "Send Your Suggestion",
                    sub = "Share ideas directly with the admin",
                    icon = Icons.Default.Lightbulb,
                    onClick = {
                        suggestionName = userProfile?.name.orEmpty()
                        showSuggestionDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader(title = "General Workspace Settings")
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            ) {
                SettingTile(
                    title = "Data Security Policy",
                    sub = "Your data stays private and protected",
                    icon = Icons.Default.Security,
                    onClick = { showSecurityDialog = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SettingTile(
                    title = "Remove Demo Prompts",
                    sub = "Hide starter examples from Home",
                    icon = Icons.Default.DeleteOutline,
                    textColor = MaterialTheme.colorScheme.error,
                    onClick = { viewModel.removeDemoPrompts() }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SettingTile(
                    title = "System Terms of Services",
                    sub = "100% halal, ethical and safe usage",
                    icon = Icons.Default.Gavel,
                    onClick = { showTermsDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Account Security")
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            ) {
                SettingTile(
                    title = "Log Out",
                    sub = "Sign out and return to login",
                    icon = Icons.Default.Logout,
                    textColor = MaterialTheme.colorScheme.error,
                    onClick = { viewModel.logOut() }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SettingTile(
                    title = "Delete Account Data",
                    sub = "Deletes profile and prompts from local storage",
                    icon = Icons.Default.DeleteForever,
                    textColor = MaterialTheme.colorScheme.error,
                    onClick = { viewModel.deleteUserAccount() }
                )
            }

            Spacer(modifier = Modifier.height(110.dp))
        }

        // Send Feedback Dialog Redesign
        if (showFeedbackDialog) {
            Dialog(onDismissRequest = { showFeedbackDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Rate Prompt Arrange Experience", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            for (star in 1..5) {
                                val isLit = star <= userRating
                                IconButton(onClick = { userRating = star }, modifier = Modifier.size(44.dp)) {
                                    Icon(
                                        imageVector = if (isLit) Icons.Default.Star else Icons.Default.StarOutline,
                                        contentDescription = "$star Stars",
                                        tint = if (isLit) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            label = { Text("How can we customize further?") },
                            placeholder = { Text("What did you enjoy about the custom nest redesign...", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            minLines = 3
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showFeedbackDialog = false }) {
                                Text("Discard")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val body = "Prompt Arrange Feedback\n\nName: ${userProfile?.name ?: "Guest User"}\nRating: $userRating/5\nFeedback: ${feedbackText.ifBlank { "No written feedback." }}"
                                    openAdminWhatsApp(
                                        context = context,
                                        message = body,
                                        onError = { viewModel.showToast("Could not open WhatsApp.") }
                                    )
                                    feedbackText = ""
                                    showFeedbackDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Send Feedback")
                            }
                        }
                    }
                }
            }
        }

        if (showSuggestionDialog) {
            Dialog(onDismissRequest = { showSuggestionDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Send Your Suggestion", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = suggestionName,
                            onValueChange = { suggestionName = it },
                            label = { Text("Your name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = suggestionMessage,
                            onValueChange = { suggestionMessage = it },
                            label = { Text("Message") },
                            placeholder = { Text("Write your suggestion...", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            minLines = 4
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showSuggestionDialog = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (suggestionName.isBlank() || suggestionMessage.isBlank()) {
                                        viewModel.showToast("Please add your name and message.")
                                    } else {
                                        val body = "Suggestion from Prompt Arrange\n\nName: ${suggestionName.trim()}\nMessage: ${suggestionMessage.trim()}"
                                        openAdminWhatsApp(
                                            context = context,
                                            message = body,
                                            onError = { viewModel.showToast("Could not open WhatsApp.") }
                                        )
                                        suggestionMessage = ""
                                        showSuggestionDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Submit")
                            }
                        }
                    }
                }
            }
        }

        if (showSecurityDialog) {
            InfoDialog(
                title = "Data Security Policy",
                icon = Icons.Default.Security,
                lines = listOf(
                    "Your prompts are stored locally on your phone using SQLite Room.",
                    "Guest mode keeps work offline by default.",
                    "Feedback and suggestions open WhatsApp only after you press submit.",
                    "We do not sell, expose, or misuse user data."
                ),
                onDismiss = { showSecurityDialog = false }
            )
        }

        if (showTermsDialog) {
            InfoDialog(
                title = "Terms & Ethical Use",
                icon = Icons.Default.Gavel,
                lines = listOf(
                    "Prompt Arrange is designed as a 100% halal and ethical productivity app.",
                    "Use it for lawful, respectful, and beneficial prompt organization.",
                    "Do not store harmful, illegal, abusive, or deceptive content.",
                    "You remain responsible for the prompts and content you create."
                ),
                onDismiss = { showTermsDialog = false }
            )
        }
    }
}

private fun profileInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "PA"
    }
}

@Composable
fun SettingTile(
    title: String,
    sub: String,
    icon: ImageVector,
    textColor: Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(BrandPurple.copy(alpha = 0.08f), shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = BrandPurple, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = textColor)
                Text(text = sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(Icons.Default.ChevronRight, "Proceed", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun InfoDialog(
    title: String,
    icon: ImageVector,
    lines: List<String>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(BrandPurple.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = title, tint = BrandPurple, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(18.dp))
                for (line in lines) {
                    Row(
                        modifier = Modifier.padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(5.dp)
                                .background(BrandPurple, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Got it")
                }
            }
        }
    }
}

private fun openAdminWhatsApp(
    context: Context,
    message: String,
    onError: () -> Unit
) {
    val encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
    val uri = Uri.parse("https://wa.me/8801518657869?text=$encodedMessage")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        onError()
    }
}
