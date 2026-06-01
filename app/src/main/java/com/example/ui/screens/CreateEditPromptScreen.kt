package com.example.ui.screens

import android.content.Context
import android.content.Intent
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

// 10. CREATE / EDIT PROMPT WORKSPACE FORM
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateEditPromptScreen(viewModel: PromptViewModel, isEdit: Boolean) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    val title by viewModel.formTitle.collectAsStateWithLifecycle()
    val content by viewModel.formContent.collectAsStateWithLifecycle()
    val categoryName by viewModel.formCategoryName.collectAsStateWithLifecycle()
    val aiTool by viewModel.formAiTool.collectAsStateWithLifecycle()
    val isFavorite by viewModel.formIsFavorite.collectAsStateWithLifecycle()

    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showToolDropdown by remember { mutableStateOf(false) }

    val toolsList = listOf("ChatGPT", "Gemini", "Claude", "Perplexity", "Midjourney", "Copilot", "Generic")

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEdit) "Configure Blueprint" else "Create Prompt",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { if (isEdit) viewModel.updatePrompt() else viewModel.savePrompt() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                    modifier = Modifier.testTag("save_prompt_button")
                ) {
                    Icon(Icons.Default.Check, "Save Draft")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Prompt")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.formTitle.value = it },
                label = { Text("Descriptive Title *") },
                placeholder = { Text("e.g., SEO Article Copywriter Expert", fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_title_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPurple, focusedLabelColor = BrandPurple)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { viewModel.formContent.value = it },
                label = { Text("Prompt Core Instructions *") },
                placeholder = { Text("Act as a system administrator to formulate queries...", fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .testTag("form_content_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPurple, focusedLabelColor = BrandPurple)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Side-by-side Dropdown pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Category Pick Card
                Box(modifier = Modifier.weight(1f).height(66.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .clickable { showCategoryDropdown = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Folder Group", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = categoryName, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Default.ArrowDropDown, "dropdown icon", tint = BrandPurple)
                        }
                    }

                    DropdownMenu(
                        expanded = showCategoryDropdown,
                        onDismissRequest = { showCategoryDropdown = false }
                    ) {
                        for (cat in categories) {
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    viewModel.formCategoryName.value = cat.name
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }

                // AI Tool Picker Card
                Box(modifier = Modifier.weight(1f).height(66.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .clickable { showToolDropdown = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Target AI Model", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = aiTool, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Icon(Icons.Default.ArrowDropDown, "model drop", tint = BrandPurple)
                        }
                    }

                    DropdownMenu(
                        expanded = showToolDropdown,
                        onDismissRequest = { showToolDropdown = false }
                    ) {
                        for (tool in toolsList) {
                            DropdownMenuItem(
                                text = { Text(tool) },
                                onClick = {
                                    viewModel.formAiTool.value = tool
                                    showToolDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tactile favorite block
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(imageVector = Icons.Default.FavoriteBorder, contentDescription = "favorites toggle", tint = BrandPurple)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Add to Quick Access Nest?", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Flags it onto saved shortcut folders immediately.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Checkbox(
                    checked = isFavorite,
                    onCheckedChange = { viewModel.formIsFavorite.value = it },
                    colors = CheckboxDefaults.colors(checkedColor = BrandPurple)
                )
            }

            Spacer(modifier = Modifier.height(120.dp))
        }
    }
}
