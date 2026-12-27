package com.status.saver.feature.recent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import coil.size.Precision
import com.status.saver.R
import kotlinx.coroutines.launch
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
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasResumedOnce by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (hasResumedOnce) {
                    viewModel.refreshSilently()
                } else {
                    hasResumedOnce = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val downloadedText = stringResource(R.string.msg_downloaded_to_gallery)
    val alreadyDownloadedText = stringResource(R.string.msg_already_downloaded)

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        val resolvedText = when (message) {
            RecentSnackbarMessage.Downloaded -> downloadedText
            RecentSnackbarMessage.AlreadyDownloaded -> alreadyDownloadedText
            is RecentSnackbarMessage.Text -> message.value
        }
        snackbarHostState.showSnackbar(resolvedText)
        viewModel.consumeSnackbar()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                            text = stringResource(R.string.selected_count, uiState.selectedUris.size),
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
                            Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.action_download))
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
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.recent_subtitle),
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
                            text = stringResource(
                                R.string.recent_downloading_progress,
                                progress.completed,
                                progress.total,
                                progress.currentFileName
                            ),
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
                onSelectFilter = { filter ->
                    viewModel.selectFilter(filter)
                    coroutineScope.launch { gridState.scrollToItem(0) }
                },
                onReselectFilter = {
                    coroutineScope.launch { gridState.animateScrollToItem(0) }
                },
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
                            title = stringResource(R.string.recent_folder_needed_title),
                            description = uiState.error!!.userMessage,
                            primaryActionLabel = stringResource(R.string.recent_reconnect_folder),
                            onPrimaryAction = onOpenOnboarding,
                            secondaryActionLabel = stringResource(R.string.recent_try_refreshing),
                            onSecondaryAction = { viewModel.refresh() }
                        )
                    }
                    uiState.visibleItems.isEmpty() -> {
                        StatePlaceholderCard(
                            icon = Icons.Rounded.PhotoLibrary,
                            title = stringResource(R.string.recent_empty_title),
                            description = stringResource(R.string.recent_empty_desc),
                            primaryActionLabel = stringResource(R.string.action_refresh),
                            onPrimaryAction = { viewModel.refresh() }
                        )
                    }
                    else -> {
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Adaptive(minSize = 152.dp),
                            contentPadding = PaddingValues(AppSpacing.lg),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = uiState.visibleItems,
                                key = { _, item -> item.sourceUri },
                                contentType = { _, item -> item.mediaType }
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
            title = { Text(stringResource(R.string.recent_bulk_complete_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(stringResource(R.string.recent_bulk_downloaded, summary.savedCount))
                    Text(stringResource(R.string.recent_bulk_skipped, summary.skippedDuplicateCount))
                    if (summary.failedCount > 0) {
                        Text(
                            text = stringResource(R.string.recent_bulk_failed, summary.failedCount),
                            color = AppColors.Error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissBulkSummary() }) {
                    Text(stringResource(R.string.action_done))
                }
            },
            dismissButton = if (summary.failedCount > 0) {
                {
                    TextButton(onClick = { viewModel.retryFailed(summary) }) {
                        Text(stringResource(R.string.action_retry_failed))
                    }
                }
            } else null
        )
    }
}

private val CardBottomScrim = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color(0xBB000000))
)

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
    val imageRequest = remember(item.sourceUri, item.mediaType) {
        ImageRequest.Builder(context)
            .data(item.sourceUri)
            .size(240, 300)
            .precision(Precision.INEXACT)
            .apply {
                if (item.mediaType == MediaType.VIDEO) {
                    videoFrameMillis(0L)
                }
            }
            .crossfade(false)
            .build()
    }
    val sizeText = remember(item.sizeBytes) { FormatUtils.formatFileSize(item.sizeBytes) }
    val timeText = remember(item.lastModified) { FormatUtils.formatRelativeTime(item.lastModified) }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        StatusVaultThemeDefaults.extendedColors.border
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .clip(AppShapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(if (isSelected) 2.dp else 1.dp, borderColor, AppShapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        AsyncImage(
            model = imageRequest,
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
                .background(CardBottomScrim)
        )

        // Top-left video badge
        if (item.mediaType == MediaType.VIDEO) {
            VideoDurationBadge(
                durationText = if (item.durationMs > 0L) FormatUtils.formatDuration(item.durationMs) else null,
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
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(AppSpacing.sm)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AppColors.Success)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DownloadDone,
                    contentDescription = "Already saved",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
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
                    text = sizeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            if (!isSelectionMode) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (item.isSaved) AppColors.Success else MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onSaveClick)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (item.isSaved) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = if (item.isSaved) stringResource(R.string.action_downloaded) else stringResource(R.string.action_download),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
