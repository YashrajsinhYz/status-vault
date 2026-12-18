package com.status.saver.feature.recent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.status.saver.core.common.FormatUtils
import com.status.saver.core.designsystem.AppColors
import com.status.saver.core.designsystem.AppShapes
import com.status.saver.core.designsystem.AppSpacing
import com.status.saver.core.designsystem.MediaFilterChipRow
import com.status.saver.core.designsystem.StatePlaceholderCard
import com.status.saver.core.designsystem.StatusVaultThemeDefaults
import com.status.saver.core.designsystem.VideoDurationBadge
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.StatusItem

@Composable
fun RecentScreen(
    onOpenViewer: (index: Int, items: List<StatusItem>) -> Unit,
    onOpenOnboarding: () -> Unit,
    viewModel: RecentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (uiState.isSelectionMode) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = { viewModel.toggleSelectionMode() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Exit selection")
                        }
                    },
                    title = {
                        Text(
                            text = "${uiState.selectedUris.size} selected",
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (uiState.selectedUris.size == uiState.visibleItems.size) {
                                    viewModel.deselectAll()
                                } else {
                                    viewModel.selectAllVisible()
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all visible")
                        }
                        IconButton(
                            onClick = { viewModel.shareSelected() },
                            enabled = uiState.selectedUris.isNotEmpty()
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share selected")
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.saveSelected()
                            },
                            enabled = uiState.selectedUris.isNotEmpty()
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save selected")
                        }
                    }
                )
            } else {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text(
                                text = "StatusVault",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Recent statuses",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusVaultThemeDefaults.extendedColors.secondaryText
                            )
                        }
                    },
                    actions = {
                        if (uiState.visibleItems.isNotEmpty()) {
                            IconButton(onClick = { viewModel.toggleSelectionMode() }) {
                                Icon(Icons.Rounded.Checklist, contentDescription = "Select items")
                            }
                        }
                        IconButton(onClick = { viewModel.refresh() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh statuses")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.bulkProgress != null) {
                val progress = uiState.bulkProgress!!
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.xs),
                    shape = AppShapes.medium
                ) {
                    Column(modifier = Modifier.padding(AppSpacing.md)) {
                        Text(
                            text = "Saving ${progress.completed}/${progress.total}: ${progress.currentFileName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(AppSpacing.xs))
                        LinearProgressIndicator(
                            progress = {
                                if (progress.total > 0) progress.completed.toFloat() / progress.total else 0f
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            MediaFilterChipRow(
                selectedFilter = uiState.selectedFilter,
                onSelectFilter = { viewModel.selectFilter(it) },
                counts = uiState.filterCounts,
                modifier = Modifier.padding(horizontal = AppSpacing.lg, vertical = AppSpacing.xs)
            )

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    uiState.error != null -> {
                        StatePlaceholderCard(
                            icon = Icons.Rounded.FolderOff,
                            title = "Folder access needed",
                            description = uiState.error!!.userMessage,
                            primaryActionLabel = "Reconnect Folder",
                            onPrimaryAction = onOpenOnboarding,
                            secondaryActionLabel = "Try Refreshing",
                            onSecondaryAction = { viewModel.refresh() }
                        )
                    }
                    uiState.visibleItems.isEmpty() -> {
                        StatePlaceholderCard(
                            icon = Icons.Rounded.PhotoLibrary,
                            title = "No statuses found",
                            description = "Open WhatsApp, view the statuses you want to keep, and pull down to refresh.",
                            primaryActionLabel = "Refresh",
                            onPrimaryAction = { viewModel.refresh() }
                        )
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 152.dp),
                            contentPadding = PaddingValues(AppSpacing.lg),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = uiState.visibleItems,
                                key = { _, item -> item.sourceUri }
                            ) { index, item ->
                                StatusGridCard(
                                    item = item,
                                    isSelected = item.sourceUri in uiState.selectedUris,
                                    isSelectionMode = uiState.isSelectionMode,
                                    isSaving = item.sourceUri in uiState.savingUris,
                                    onClick = {
                                        if (uiState.isSelectionMode) {
                                            viewModel.toggleItemSelection(item.sourceUri)
                                        } else {
                                            onOpenViewer(index, uiState.visibleItems)
                                        }
                                    },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.toggleItemSelection(item.sourceUri)
                                    },
                                    onSaveClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.saveSingle(item)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.bulkSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissBulkSummary() },
            title = { Text("Bulk save complete") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text("Saved: ${summary.savedCount}")
                    Text("Skipped (already saved): ${summary.skippedDuplicateCount}")
                    if (summary.failedCount > 0) {
                        Text(
                            text = "Failed: ${summary.failedCount}",
                            color = AppColors.Error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissBulkSummary() }) {
                    Text("Done")
                }
            },
            dismissButton = if (summary.failedCount > 0) {
                {
                    TextButton(onClick = { viewModel.retryFailed(summary) }) {
                        Text("Retry Failed")
                    }
                }
            } else null
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StatusGridCard(
    item: StatusItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    isSaving: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val context = LocalContext.current
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        StatusVaultThemeDefaults.extendedColors.border
    }

    Surface(
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .clip(AppShapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.sourceUri)
                    .size(480)
                    .crossfade(true)
                    .build(),
                contentDescription = item.fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom gradient scrim for legible metadata
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xBB000000))
                        )
                    )
            )

            // Top-left video badge
            if (item.mediaType == MediaType.VIDEO) {
                VideoDurationBadge(
                    durationText = FormatUtils.formatDuration(item.durationMs),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(AppSpacing.sm)
                )
            }

            // Top-right selection checkbox or saved indicator
            if (isSelectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Selected" else "Not selected",
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(AppSpacing.sm)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else Color.Black.copy(alpha = 0.35f))
                )
            } else if (item.isSaved) {
                Surface(
                    shape = CircleShape,
                    color = AppColors.Success,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(AppSpacing.sm)
                        .size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = "Already saved",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Bottom metadata + save button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = FormatUtils.formatFileSize(item.sizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                    Text(
                        text = FormatUtils.formatRelativeTime(item.lastModified),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                if (!isSelectionMode) {
                    Surface(
                        onClick = onSaveClick,
                        shape = CircleShape,
                        color = if (item.isSaved) AppColors.Success else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (item.isSaved) Icons.Rounded.DownloadDone else Icons.Rounded.BookmarkAdd,
                                    contentDescription = if (item.isSaved) "Saved" else "Save status",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
