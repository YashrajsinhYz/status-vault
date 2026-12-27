package com.status.saver.feature.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import coil.size.Precision
import com.status.saver.R
import kotlinx.coroutines.launch
import com.status.saver.core.common.AppResult
import com.status.saver.core.common.FormatUtils
import com.status.saver.core.designsystem.AppColors
import com.status.saver.core.designsystem.AppShapes
import com.status.saver.core.designsystem.AppSpacing
import com.status.saver.core.designsystem.MediaFilterChipRow
import com.status.saver.core.designsystem.StatePlaceholderCard
import com.status.saver.core.designsystem.StatusVaultThemeDefaults
import com.status.saver.domain.model.MediaFilter
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.SavedMediaItem
import com.status.saver.domain.model.SortOrder
import com.status.saver.domain.repository.PreferencesRepository
import com.status.saver.domain.repository.SavedMediaRepository
import com.status.saver.domain.usecase.DeleteSavedMedia
import com.status.saver.domain.usecase.GetSavedMedia
import com.status.saver.platform.sharing.ShareManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedUiState(
    val allItems: List<SavedMediaItem> = emptyList(),
    val selectedFilter: MediaFilter = MediaFilter.ALL,
    val favoritesOnly: Boolean = false,
    val sortOrder: SortOrder = SortOrder.NEWEST,
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val showDeleteConfirm: Boolean = false,
    val snackbarMessage: String? = null
) {
    val visibleItems: List<SavedMediaItem>
        get() {
            val filtered = allItems.filter { item ->
                val matchesType = when (selectedFilter) {
                    MediaFilter.ALL -> true
                    MediaFilter.PHOTOS -> item.mediaType == MediaType.IMAGE
                    MediaFilter.VIDEOS -> item.mediaType == MediaType.VIDEO
                }
                val matchesFav = !favoritesOnly || item.isFavorite
                matchesType && matchesFav
            }
            return when (sortOrder) {
                SortOrder.NEWEST -> filtered.sortedByDescending { it.savedAt }
                SortOrder.OLDEST -> filtered.sortedBy { it.savedAt }
                SortOrder.LARGEST -> filtered.sortedByDescending { it.sizeBytes }
            }
        }
}

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val getSavedMedia: GetSavedMedia,
    private val deleteSavedMedia: DeleteSavedMedia,
    private val savedMediaRepository: SavedMediaRepository,
    private val preferencesRepository: PreferencesRepository,
    private val shareManager: ShareManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            _uiState.update { it.copy(sortOrder = prefs.defaultSortOrder) }
            // Safely prune stale DB records if files were externally deleted
            savedMediaRepository.pruneStaleRecords()
        }
        viewModelScope.launch {
            getSavedMedia().collect { items ->
                _uiState.update { it.copy(allItems = items) }
            }
        }
    }

    fun selectFilter(filter: MediaFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleFavoritesOnly() {
        _uiState.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun setSortOrder(order: SortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun toggleFavorite(item: SavedMediaItem) {
        viewModelScope.launch {
            savedMediaRepository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun toggleSelection(id: Long) {
        _uiState.update { state ->
            val next = if (id in state.selectedIds) state.selectedIds - id else state.selectedIds + id
            state.copy(isSelectionMode = next.isNotEmpty(), selectedIds = next)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(isSelectionMode = false, selectedIds = emptySet()) }
    }

    fun requestDeleteSelected() {
        if (_uiState.value.selectedIds.isNotEmpty()) {
            _uiState.update { it.copy(showDeleteConfirm = true) }
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteConfirm = false) }
    }

    fun confirmDeleteSelected() {
        val state = _uiState.value
        val toDelete = state.allItems.filter { it.id in state.selectedIds }
        viewModelScope.launch {
            when (val result = deleteSavedMedia(toDelete, deletePhysicalFile = true)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            showDeleteConfirm = false,
                            isSelectionMode = false,
                            selectedIds = emptySet(),
                            snackbarMessage = "Deleted ${result.data} item(s)"
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            showDeleteConfirm = false,
                            snackbarMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun shareSelected() {
        val items = _uiState.value.allItems
            .filter { it.id in _uiState.value.selectedIds }
            .map { it.savedUri to it.mimeType }
        val result = shareManager.shareMultipleMedia(items)
        if (result is AppResult.Error) {
            _uiState.update { it.copy(snackbarMessage = result.error.userMessage) }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedScreen(
    onOpenViewer: (index: Int, items: List<SavedMediaItem>) -> Unit,
    viewModel: SavedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSortMenu by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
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
                        IconButton(onClick = { viewModel.clearSelection() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel selection")
                        }
                    },
                    title = { Text(stringResource(R.string.selected_count, uiState.selectedIds.size)) },
                    actions = {
                        IconButton(onClick = { viewModel.shareSelected() }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share selected")
                        }
                        IconButton(onClick = { viewModel.requestDeleteSelected() }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete selected",
                                tint = AppColors.Error
                            )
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
                            Text(stringResource(R.string.saved_title), style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = stringResource(R.string.saved_count_subtitle, uiState.allItems.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusVaultThemeDefaults.extendedColors.secondaryText
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort saved media")
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOrder.entries.forEach { order ->
                                    DropdownMenuItem(
                                        text = { Text(order.label) },
                                        onClick = {
                                            viewModel.setSortOrder(order)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaFilterChipRow(
                    selectedFilter = uiState.selectedFilter,
                    onSelectFilter = { filter ->
                        viewModel.selectFilter(filter)
                        coroutineScope.launch { gridState.scrollToItem(0) }
                    },
                    onReselectFilter = {
                        coroutineScope.launch { gridState.animateScrollToItem(0) }
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = uiState.favoritesOnly,
                    onClick = { viewModel.toggleFavoritesOnly() },
                    label = {
                        Icon(
                            imageVector = if (uiState.favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorites only",
                            tint = if (uiState.favoritesOnly) AppColors.Favorite else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    shape = AppShapes.large
                )
            }

            if (uiState.visibleItems.isEmpty()) {
                StatePlaceholderCard(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = if (uiState.favoritesOnly) {
                        stringResource(R.string.saved_empty_favorites_title)
                    } else {
                        stringResource(R.string.saved_empty_title)
                    },
                    description = if (uiState.favoritesOnly) {
                        stringResource(R.string.saved_empty_favorites_desc)
                    } else {
                        stringResource(R.string.saved_empty_desc)
                    }
                )
            } else {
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
                        key = { _, item -> item.id },
                        contentType = { _, item -> item.mediaType }
                    ) { index, item ->
                        SavedMediaCard(
                            item = item,
                            isSelected = item.id in uiState.selectedIds,
                            isSelectionMode = uiState.isSelectionMode,
                            onClick = {
                                if (uiState.isSelectionMode) {
                                    viewModel.toggleSelection(item.id)
                                } else {
                                    onOpenViewer(index, uiState.visibleItems)
                                }
                            },
                            onLongClick = { viewModel.toggleSelection(item.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(item) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteDialog() },
            title = { Text(stringResource(R.string.saved_delete_confirm_title, uiState.selectedIds.size)) },
            text = { Text(stringResource(R.string.saved_delete_confirm_desc)) },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmDeleteSelected() }) {
                    Text(stringResource(R.string.action_delete), color = AppColors.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteDialog() }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

private val SavedCardBottomScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0xBB000000))
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SavedMediaCard(
    item: SavedMediaItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current
    val imageRequest = remember(item.savedUri, item.mediaType) {
        ImageRequest.Builder(context)
            .data(item.savedUri)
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
    Surface(
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else StatusVaultThemeDefaults.extendedColors.border
        ),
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
                model = imageRequest,
                contentDescription = item.fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .background(SavedCardBottomScrim)
            )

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
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(AppSpacing.sm),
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
                        text = FormatUtils.formatRelativeTime(item.savedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                if (!isSelectionMode) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Toggle favorite",
                            tint = if (item.isFavorite) AppColors.Favorite else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
