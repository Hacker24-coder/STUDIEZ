package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NoteFileType
import com.example.data.StudyNote
import com.example.data.StudyNoteStorage
import com.example.ui.components.StudiezCircularIconButton
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezLiquidDropAnchor
import com.example.ui.components.StudiezLiquidDropItem
import com.example.ui.components.StudiezLiquidDropPanel
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors
import com.example.viewmodel.NoteFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DOC_MIME_TYPES = arrayOf(
    "text/plain",
    "text/markdown",
    "text/csv",
    "text/*",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "application/rtf",
)

@Composable
fun NotesScreen(
    isPremium: Boolean,
    waitlistJoined: Boolean,
    notes: List<StudyNote>,
    isUploading: Boolean,
    onOpenDrawer: () -> Unit,
    onJoinWaitlist: () -> Unit,
    onOpenPricing: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onUploadNote: (uri: Uri, preferredType: NoteFileType) -> Unit,
    onDeleteNote: (StudyNote) -> Unit,
    onOpenNoteExternal: (StudyNote) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    var activeFilter by remember { mutableStateOf(NoteFilter.ALL) }
    var previewingNote by remember { mutableStateOf<StudyNote?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) onUploadNote(uri, NoteFileType.PDF)
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) onUploadNote(uri, NoteFileType.IMAGE)
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) onUploadNote(uri, NoteFileType.DOC)
    }

    val uploadMenuItems = remember(pdfPickerLauncher, imagePickerLauncher, docPickerLauncher) {
        listOf(
            StudiezLiquidDropItem(
                label = "Upload PDF",
                icon = Icons.Outlined.PictureAsPdf,
                testTag = "notes_upload_pdf_item",
                onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
            ),
            StudiezLiquidDropItem(
                label = "Upload Image",
                icon = Icons.Outlined.Image,
                testTag = "notes_upload_image_item",
                onClick = {
                    imagePickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
            ),
            StudiezLiquidDropItem(
                label = "Upload Document",
                icon = Icons.Outlined.Description,
                testTag = "notes_upload_doc_item",
                onClick = { docPickerLauncher.launch(DOC_MIME_TYPES) },
            ),
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.nav_notes),
            onMenuClick = onOpenDrawer,
            onAiClick = onOpenAiAssistant,
            aiLocked = !isPremium,
        )

        if (!isPremium) {
            // Clean, lock-free Premium upgrade gate for Free accounts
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
                        .testTag("notes_premium_gate_card"),
                    borderColor = primary.copy(alpha = 0.40f),
                    alphaOverride = 0.94f,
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
                                .border(1.dp, primary.copy(alpha = 0.34f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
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
                                text = "Upload & Organize Notes",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Upload PDFs, lecture photos, and text documents. Preview them right inside STUDIEZ or open anytime on Premium.",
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
                                text = if (waitlistJoined) "You're on the Premium waitlist" else "Join Paid Premium waitlist",
                                enabled = !waitlistJoined,
                                onClick = onJoinWaitlist,
                                modifier = Modifier.fillMaxWidth(),
                                testTagName = "notes_join_waitlist_button",
                            )
                            StudiezSecondaryButton(
                                text = "View Plans & Pricing",
                                onClick = onOpenPricing,
                                modifier = Modifier.fillMaxWidth(),
                                testTagName = "notes_view_pricing_button",
                            )
                        }
                    }
                }
            }
            return
        }

        // Full Premium Notes Vault
        val filteredNotes = remember(notes, activeFilter) {
            when (activeFilter) {
                NoteFilter.ALL -> notes
                NoteFilter.PDF -> notes.filter { it.fileTypeEnum == NoteFileType.PDF }
                NoteFilter.IMAGE -> notes.filter { it.fileTypeEnum == NoteFileType.IMAGE }
                NoteFilter.DOC -> notes.filter { it.fileTypeEnum == NoteFileType.DOC }
            }
        }

        val countsByFilter = remember(notes) {
            mapOf(
                NoteFilter.ALL to notes.size,
                NoteFilter.PDF to notes.count { it.fileTypeEnum == NoteFileType.PDF },
                NoteFilter.IMAGE to notes.count { it.fileTypeEnum == NoteFileType.IMAGE },
                NoteFilter.DOC to notes.count { it.fileTypeEnum == NoteFileType.DOC },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("notes_list"),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 20.dp,
                    bottom = 40.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header + Upload Liquid-Drop Button
                item(key = "notes_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "STUDY LIBRARY",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = extended.onSurfaceMuted,
                            )
                            Text(
                                text = "Upload notes",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Tap any note to preview in-app or open.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        StudiezLiquidDropAnchor(
                            items = uploadMenuItems,
                            preferredAlignment = Alignment.TopEnd,
                            headerLabel = "UPLOAD NOTE",
                            menuTestTag = "notes_upload_menu",
                        ) { openMenu ->
                            Row(
                                modifier = Modifier
                                    .testTag("notes_header_upload_button")
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(CircleShape)
                                    .background(primary)
                                    .clickable(enabled = !isUploading, onClick = openMenu)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Upload notes",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Upload",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }

                // Uploading Progress Bar
                if (isUploading) {
                    item(key = "notes_uploading_banner") {
                        StudiezGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    color = primary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Importing and saving your note...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape),
                                color = primary,
                                trackColor = extended.surfaceElevated,
                            )
                        }
                    }
                }

                // Segregated Type Filter Chips (All, PDFs, Images, Docs)
                item(key = "notes_filter_tabs") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NoteFilter.entries.forEach { filter ->
                            val isSelected = activeFilter == filter
                            val count = countsByFilter[filter] ?: 0
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) primary else extended.surfaceElevated.copy(alpha = 0.72f),
                                animationSpec = tween(durationMillis = 180),
                                label = "noteFilterBg",
                            )
                            val textColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                animationSpec = tween(durationMillis = 180),
                                label = "noteFilterText",
                            )

                            Row(
                                modifier = Modifier
                                    .testTag("notes_filter_${filter.name.lowercase()}")
                                    .defaultMinSize(minHeight = 42.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) primary else extended.glassBorder,
                                        shape = CircleShape,
                                    )
                                    .clickable { activeFilter = filter }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = textColor,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                                            } else {
                                                extended.surfaceBlack.copy(alpha = 0.35f)
                                            },
                                        )
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = textColor,
                                    )
                                }
                            }
                        }
                    }
                }

                // Empty State vs Uploaded Notes List
                if (filteredNotes.isEmpty()) {
                    item(key = "notes_empty_state") {
                        StudiezGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notes_empty_card"),
                            contentPadding = PaddingValues(26.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(primary.copy(alpha = 0.15f))
                                        .border(1.dp, primary.copy(alpha = 0.32f), RoundedCornerShape(18.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.UploadFile,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (activeFilter == NoteFilter.ALL) {
                                            "Upload your study notes"
                                        } else {
                                            "No ${activeFilter.label.lowercase()} uploaded yet"
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = "Add PDFs, whiteboard photos, or text documents. Preview them instantly or open them whenever you need.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extended.onSurfaceMuted,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                StudiezLiquidDropAnchor(
                                    items = uploadMenuItems,
                                    preferredAlignment = Alignment.TopCenter,
                                    headerLabel = "CHOOSE FILE TYPE",
                                    menuTestTag = "notes_empty_upload_menu",
                                ) { openMenu ->
                                    StudiezPrimaryButton(
                                        text = "Upload notes",
                                        leadingIcon = Icons.Rounded.UploadFile,
                                        enabled = !isUploading,
                                        onClick = openMenu,
                                        testTagName = "notes_empty_upload_button",
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(filteredNotes, key = { it.id }) { note ->
                        StudyNoteCard(
                            note = note,
                            onPreview = { previewingNote = note },
                            onOpen = { onOpenNoteExternal(note) },
                            onDelete = { onDeleteNote(note) },
                        )
                    }
                }
            }
        }
    }

    val activePreview = previewingNote
    if (activePreview != null) {
        NotePreviewDialog(
            note = activePreview,
            onDismiss = { previewingNote = null },
            onOpenExternal = { onOpenNoteExternal(activePreview) },
            onDelete = {
                previewingNote = null
                onDeleteNote(activePreview)
            },
        )
    }
}

@Composable
private fun StudyNoteCard(
    note: StudyNote,
    onPreview: () -> Unit,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val typeEnum = note.fileTypeEnum

    val typeIcon: ImageVector = when (typeEnum) {
        NoteFileType.PDF -> Icons.Outlined.PictureAsPdf
        NoteFileType.IMAGE -> Icons.Outlined.Image
        NoteFileType.DOC -> Icons.Outlined.Description
    }

    val metaParts = buildList {
        add(typeEnum.displayLabel)
        if (typeEnum == NoteFileType.PDF && note.pageCount > 0L) {
            add(if (note.pageCount == 1L) "1 page" else "${note.pageCount} pages")
        }
        add(StudyNoteStorage.formatFileSize(note.sizeBytes))
        formatNoteDate(note.createdAt?.toDate())?.let { add(it) }
    }.joinToString(" · ")

    StudiezGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}"),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onPreview,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(primary.copy(alpha = 0.14f))
                    .border(1.dp, primary.copy(alpha = 0.30f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = typeIcon,
                    contentDescription = typeEnum.displayLabel,
                    tint = primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = metaParts,
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("note_delete_${note.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete note",
                    tint = extended.onSurfaceMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        if (note.textExcerpt.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = note.textExcerpt,
                style = MaterialTheme.typography.bodySmall,
                color = extended.onSurfaceMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extended.surfaceElevated.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .testTag("note_preview_${note.id}")
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.14f))
                    .border(1.dp, primary.copy(alpha = 0.34f), CircleShape)
                    .clickable(onClick = onPreview)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Preview",
                    style = MaterialTheme.typography.labelLarge,
                    color = primary,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .testTag("note_open_${note.id}")
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(CircleShape)
                    .background(extended.surfaceElevated.copy(alpha = 0.78f))
                    .border(1.dp, extended.glassBorder, CircleShape)
                    .clickable(onClick = onOpen)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun NotePreviewDialog(
    note: StudyNote,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val typeEnum = note.fileTypeEnum

    var isLoading by remember(note.id) { mutableStateOf(true) }
    var renderedBitmap by remember(note.id) { mutableStateOf<Bitmap?>(null) }
    var fullText by remember(note.id) { mutableStateOf("") }
    var pdfPageIndex by remember(note.id) { mutableIntStateOf(0) }
    var pdfTotalPages by remember(note.id) { mutableIntStateOf(note.pageCount.toInt().coerceAtLeast(0)) }
    var fileMissingOnDevice by remember(note.id) { mutableStateOf(false) }

    LaunchedEffect(note.id, pdfPageIndex) {
        isLoading = true
        val file = StudyNoteStorage.resolveLocalFile(context, note.localFileName)
        if (!file.exists()) {
            fileMissingOnDevice = true
            renderedBitmap = null
            fullText = note.textExcerpt
            isLoading = false
            return@LaunchedEffect
        }
        fileMissingOnDevice = false
        when (typeEnum) {
            NoteFileType.PDF -> {
                val (bmp, total) = StudyNoteStorage.renderPdfPage(file, pdfPageIndex)
                renderedBitmap = bmp
                if (total > 0) pdfTotalPages = total
            }

            NoteFileType.IMAGE -> {
                renderedBitmap = StudyNoteStorage.decodeImagePreview(file)
            }

            NoteFileType.DOC -> {
                fullText = StudyNoteStorage.readFullText(file).ifBlank { note.textExcerpt }
            }
        }
        isLoading = false
    }

    StudiezLiquidDropPanel(
        onDismissRequest = onDismiss,
        panelTestTag = "note_preview_panel",
        maxWidth = 520.dp,
        scrollable = false,
        contentPadding = PaddingValues(18.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${typeEnum.displayLabel} · ${StudyNoteStorage.formatFileSize(note.sizeBytes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.onSurfaceMuted,
                )
            }
            Spacer(Modifier.width(8.dp))
            StudiezCircularIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close preview",
                onClick = onDismiss,
                testTagName = "note_preview_close_button",
            )
        }

        // Preview Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp, max = 380.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(extended.surfaceElevated.copy(alpha = 0.72f))
                .border(1.dp, extended.glassBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        color = primary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp),
                    )
                }

                fileMissingOnDevice && fullText.isBlank() -> {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Preview unavailable on this device",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "This note metadata synced from another device. Re-upload the file here to preview it offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.onSurfaceMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                typeEnum == NoteFileType.DOC -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                    ) {
                        Text(
                            text = fullText.ifBlank { "This document has no plain-text preview. Tap Open to view it in a document app." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                renderedBitmap != null -> {
                    Image(
                        bitmap = renderedBitmap!!.asImageBitmap(),
                        contentDescription = note.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }

                else -> {
                    Text(
                        text = "Unable to render preview. Tap Open to view with another app.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        }

        // PDF Page Stepper
        if (typeEnum == NoteFileType.PDF && pdfTotalPages > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StudiezCircularIconButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous page",
                    onClick = { if (pdfPageIndex > 0) pdfPageIndex -= 1 },
                    tint = if (pdfPageIndex > 0) MaterialTheme.colorScheme.onSurface else extended.onSurfaceMuted.copy(alpha = 0.35f),
                    testTagName = "note_pdf_prev_page",
                )
                Text(
                    text = "Page ${pdfPageIndex + 1} of $pdfTotalPages",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                StudiezCircularIconButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next page",
                    onClick = { if (pdfPageIndex < pdfTotalPages - 1) pdfPageIndex += 1 },
                    tint = if (pdfPageIndex < pdfTotalPages - 1) MaterialTheme.colorScheme.onSurface else extended.onSurfaceMuted.copy(alpha = 0.35f),
                    testTagName = "note_pdf_next_page",
                )
            }
        }

        // Action Row (Open Externally + Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StudiezSecondaryButton(
                text = "Delete",
                onClick = onDelete,
                modifier = Modifier.weight(0.9f),
                testTagName = "note_preview_delete_button",
            )
            StudiezPrimaryButton(
                text = "Open",
                leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                onClick = onOpenExternal,
                modifier = Modifier.weight(1.3f),
                testTagName = "note_preview_open_button",
            )
        }
    }
}

private fun formatNoteDate(date: Date?): String? {
    if (date == null) return null
    return runCatching {
        SimpleDateFormat("MMM d", Locale.US).format(date)
    }.getOrNull()
}
