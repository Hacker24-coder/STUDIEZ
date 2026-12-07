package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantUiState
import com.example.ai.AiChatMessage
import com.example.ui.components.StudiezCircularIconButton
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val QUICK_PROMPTS = listOf(
    "Build my study plan for today",
    "Quiz me for my next exam",
    "Prioritize my pending tasks",
    "Explain a topic step by step",
)

@Composable
fun AiAssistantScreen(
    uiState: AiAssistantUiState,
    isPremium: Boolean,
    waitlistJoined: Boolean,
    openTaskCount: Int,
    upcomingExamCount: Int,
    notesCount: Int,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onOpenPricing: () -> Unit,
    onJoinWaitlist: () -> Unit,
    onSendMessage: (text: String, attachedBitmap: Bitmap?, attachedLabel: String?) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    if (!isPremium) {
        Column(modifier = Modifier.fillMaxSize()) {
            StudiezTopBar(
                title = "AI",
                onMenuClick = onOpenDrawer,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                StudiezGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .testTag("ai_premium_locked_card"),
                    borderColor = primary.copy(alpha = 0.42f),
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(primary.copy(alpha = 0.16f))
                                .border(1.dp, primary.copy(alpha = 0.36f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = "Premium",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                )
                            }
                            Text(
                                text = "STUDIEZ AI",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Unlock your full-app AI study assistant across dashboard, tasks, timetable, calendar, focus timer, exams, notes, and settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StudiezPrimaryButton(
                                text = if (waitlistJoined) "You're on the Premium waitlist" else "Upgrade to Paid Premium",
                                enabled = !waitlistJoined,
                                onClick = onJoinWaitlist,
                                modifier = Modifier.fillMaxWidth(),
                                testTagName = "ai_locked_upgrade_button",
                            )
                            StudiezSecondaryButton(
                                text = "View Plans & Pricing",
                                onClick = onOpenPricing,
                                modifier = Modifier.fillMaxWidth(),
                                testTagName = "ai_locked_view_pricing_button",
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedLabel by remember { mutableStateOf<String?>(null) }
    var imageLoadError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    decodeScaledBitmap(context, uri, maxDimensionPx = 1024)
                }
                if (decoded != null) {
                    attachedBitmap = decoded
                    attachedLabel = "Study photo attached"
                    imageLoadError = null
                } else {
                    imageLoadError = "Could not load selected image."
                }
            }
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    fun triggerSend() {
        val text = inputText.trim()
        val bmp = attachedBitmap
        val lbl = attachedLabel
        if ((text.isEmpty() && bmp == null) || uiState.isGenerating) return
        onSendMessage(text, bmp, lbl)
        inputText = ""
        attachedBitmap = null
        attachedLabel = null
        imageLoadError = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        StudiezTopBar(
            title = "AI",
            onMenuClick = onOpenDrawer,
            trailingContent = {
                if (uiState.messages.isNotEmpty()) {
                    StudiezCircularIconButton(
                        icon = Icons.Outlined.DeleteSweep,
                        contentDescription = "Clear conversation",
                        onClick = onClearChat,
                        testTagName = "ai_clear_chat_button",
                    )
                } else {
                    Spacer(Modifier.size(40.dp))
                }
            },
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (uiState.messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = primary.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(24.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(primary.copy(alpha = 0.16f))
                                    .border(1.dp, primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = "STUDIEZ AI",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Connected to your dashboard, $openTaskCount open tasks, timetable, calendar, focus timer, $upcomingExamCount exams, $notesCount notes, and preferences (account details stay private).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Text(
                        text = "SUGGESTED PROMPTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onSurfaceMuted,
                        modifier = Modifier.padding(start = 4.dp),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        QUICK_PROMPTS.forEachIndexed { idx, prompt ->
                            StudiezGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_quick_prompt_$idx"),
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                onClick = {
                                    if (!uiState.isGenerating) {
                                        onSendMessage(prompt, null, null)
                                    }
                                },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.messages, key = { it.id }) { message ->
                        AiChatBubble(message = message)
                    }
                }
            }
        }

        // Error Banner (transparent error surfacing)
        val visibleError = uiState.errorMessage ?: imageLoadError
        if (visibleError != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = visibleError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            onDismissError()
                            imageLoadError = null
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("ai_dismiss_error_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss error",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Bottom Composer Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(extended.surfaceCard.copy(alpha = 0.94f))
                .border(1.dp, extended.glassBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (attachedLabel != null) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(primary.copy(alpha = 0.16f))
                                .border(1.dp, primary.copy(alpha = 0.35f), CircleShape)
                                .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = attachedLabel.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = primary,
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        attachedBitmap = null
                                        attachedLabel = null
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove image",
                                    tint = primary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StudiezCircularIconButton(
                        icon = Icons.Outlined.Image,
                        contentDescription = "Attach study photo",
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        tint = if (attachedBitmap != null) primary else extended.onSurfaceMuted,
                        testTagName = "ai_attach_photo_button",
                    )

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Ask about exams, tasks, or concepts...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { triggerSend() }),
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            focusedBorderColor = primary,
                            unfocusedBorderColor = extended.glassBorder,
                            cursorColor = primary,
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_prompt_input"),
                    )

                    val canSend = (inputText.isNotBlank() || attachedBitmap != null) && !uiState.isGenerating
                    Box(
                        modifier = Modifier
                            .testTag("ai_send_button")
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (canSend) primary else extended.surfaceElevated)
                            .clickable(enabled = canSend) { triggerSend() },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (uiState.isGenerating) {
                            CircularProgressIndicator(
                                color = primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send prompt",
                                tint = if (canSend) MaterialTheme.colorScheme.onPrimary else extended.onSurfaceMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiChatBubble(message: AiChatMessage) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
    ) {
        if (message.isUser) {
            Column(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                    .background(primary.copy(alpha = 0.18f))
                    .border(
                        1.dp,
                        primary.copy(alpha = 0.35f),
                        RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!message.attachedImageLabel.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = message.attachedImageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = primary,
                        )
                    }
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        } else {
            StudiezGlassCard(
                modifier = Modifier.widthIn(max = 340.dp),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "STUDIEZ AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (message.isStreaming && message.text.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            color = primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Thinking...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

private fun decodeScaledBitmap(context: Context, uri: Uri, maxDimensionPx: Int): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        while (origW / sampleSize > maxDimensionPx || origH / sampleSize > maxDimensionPx) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    } catch (_: Exception) {
        null
    }
}
