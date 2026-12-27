package com.status.saver.feature.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.status.saver.core.common.AppError
import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.BulkSaveProgress
import com.status.saver.domain.model.BulkSaveSummary
import com.status.saver.domain.model.MediaFilter
import com.status.saver.domain.model.MediaType
import com.status.saver.domain.model.StatusItem
import com.status.saver.domain.repository.StatusRepository
import com.status.saver.domain.usecase.BulkSaveStatuses
import com.status.saver.domain.usecase.SaveStatus
import com.status.saver.domain.usecase.ScanStatuses
import com.status.saver.platform.sharing.ShareManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RecentSnackbarMessage {
    data object Downloaded : RecentSnackbarMessage
    data object AlreadyDownloaded : RecentSnackbarMessage
    data class Text(val value: String) : RecentSnackbarMessage
}

data class RecentUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val allItems: List<StatusItem> = emptyList(),
    val selectedFilter: MediaFilter = MediaFilter.ALL,
    val isSelectionMode: Boolean = false,
    val selectedUris: Set<String> = emptySet(),
    val savingUris: Set<String> = emptySet(),
    val bulkProgress: BulkSaveProgress? = null,
    val bulkSummary: BulkSaveSummary? = null,
    val error: AppError? = null,
    val snackbarMessage: RecentSnackbarMessage? = null
) {
    val visibleItems: List<StatusItem>
        get() = when (selectedFilter) {
            MediaFilter.ALL -> allItems
            MediaFilter.PHOTOS -> allItems.filter { it.mediaType == MediaType.IMAGE }
            MediaFilter.VIDEOS -> allItems.filter { it.mediaType == MediaType.VIDEO }
        }

    val filterCounts: Map<MediaFilter, Int>
        get() = mapOf(
            MediaFilter.ALL to allItems.size,
            MediaFilter.PHOTOS to allItems.count { it.mediaType == MediaType.IMAGE },
            MediaFilter.VIDEOS to allItems.count { it.mediaType == MediaType.VIDEO }
        )
}

@HiltViewModel
class RecentViewModel @Inject constructor(
    private val scanStatusesUseCase: ScanStatuses,
    private val saveStatusUseCase: SaveStatus,
    private val bulkSaveStatusesUseCase: BulkSaveStatuses,
    private val statusRepository: StatusRepository,
    private val shareManager: ShareManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecentUiState(isLoading = true))
    val uiState: StateFlow<RecentUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null

    init {
        refresh(isInitial = true)
        observeSavedStatusChanges()
    }

    private fun observeSavedStatusChanges() {
        viewModelScope.launch {
            statusRepository.observeSavedSourceUris().collect { savedMap ->
                _uiState.update { state ->
                    state.copy(
                        allItems = state.allItems.map { item ->
                            val savedUri = savedMap[item.sourceUri]
                            item.copy(
                                isSaved = savedUri != null,
                                savedUri = savedUri
                            )
                        }
                    )
                }
            }
        }
    }

    fun refresh(isInitial: Boolean = false) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = isInitial && it.allItems.isEmpty(),
                    isRefreshing = !isInitial,
                    error = null
                )
            }
            when (val result = scanStatusesUseCase()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            allItems = result.data,
                            error = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = result.error
                        )
                    }
                }
            }
        }
    }

    /**
     * Silently checks for newly viewed statuses when returning from background/Recents
     * without flashing loading spinners if items are already displayed.
     */
    fun refreshSilently() {
        if (scanJob?.isActive == true) return
        scanJob = viewModelScope.launch {
            when (val result = scanStatusesUseCase()) {
                is AppResult.Success -> {
                    _uiState.update { current ->
                        if (current.allItems == result.data && current.error == null) {
                            current
                        } else {
                            current.copy(
                                isLoading = false,
                                isRefreshing = false,
                                allItems = result.data,
                                error = null
                            )
                        }
                    }
                }
                is AppResult.Error -> {
                    if (_uiState.value.allItems.isEmpty()) {
                        _uiState.update {
                            it.copy(isLoading = false, isRefreshing = false, error = result.error)
                        }
                    }
                }
            }
        }
    }

    fun selectFilter(filter: MediaFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleSelectionMode() {
        _uiState.update { state ->
            if (state.isSelectionMode) {
                state.copy(isSelectionMode = false, selectedUris = emptySet())
            } else {
                state.copy(isSelectionMode = true)
            }
        }
    }

    fun toggleItemSelection(sourceUri: String) {
        _uiState.update { state ->
            val updated = if (sourceUri in state.selectedUris) {
                state.selectedUris - sourceUri
            } else {
                state.selectedUris + sourceUri
            }
            state.copy(
                isSelectionMode = updated.isNotEmpty() || state.isSelectionMode,
                selectedUris = updated
            )
        }
    }

    fun selectAllVisible() {
        _uiState.update { state ->
            val visibleUris = state.visibleItems.map { it.sourceUri }.toSet()
            state.copy(isSelectionMode = true, selectedUris = visibleUris)
        }
    }

    fun deselectAll() {
        _uiState.update { it.copy(selectedUris = emptySet()) }
    }

    fun saveSingle(item: StatusItem) {
        if (item.sourceUri in _uiState.value.savingUris) return
        viewModelScope.launch {
            _uiState.update { it.copy(savingUris = it.savingUris + item.sourceUri) }
            when (val result = saveStatusUseCase(item)) {
                is AppResult.Success -> {
                    val message = if (result.data.wasDuplicate) {
                        RecentSnackbarMessage.AlreadyDownloaded
                    } else {
                        RecentSnackbarMessage.Downloaded
                    }
                    _uiState.update { state ->
                        state.copy(
                            savingUris = state.savingUris - item.sourceUri,
                            snackbarMessage = message
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            savingUris = state.savingUris - item.sourceUri,
                            snackbarMessage = RecentSnackbarMessage.Text(result.error.userMessage)
                        )
                    }
                }
            }
        }
    }

    fun saveSelected() {
        val state = _uiState.value
        val items = state.allItems.filter { it.sourceUri in state.selectedUris }
        if (items.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(bulkSummary = null) }
            val summary = bulkSaveStatusesUseCase(items) { progress ->
                _uiState.update { it.copy(bulkProgress = progress) }
            }
            _uiState.update {
                it.copy(
                    bulkProgress = null,
                    bulkSummary = summary,
                    isSelectionMode = false,
                    selectedUris = emptySet()
                )
            }
        }
    }

    fun retryFailed(summary: BulkSaveSummary) {
        val failedItems = summary.failedItems.map { it.status }
        if (failedItems.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(bulkSummary = null) }
            val retrySummary = bulkSaveStatusesUseCase(failedItems) { progress ->
                _uiState.update { it.copy(bulkProgress = progress) }
            }
            _uiState.update { it.copy(bulkProgress = null, bulkSummary = retrySummary) }
        }
    }

    fun shareSelected() {
        val items = _uiState.value.allItems
            .filter { it.sourceUri in _uiState.value.selectedUris }
            .map { (it.savedUri ?: it.sourceUri) to it.mimeType }
        val result = shareManager.shareMultipleMedia(items)
        if (result is AppResult.Error) {
            _uiState.update { it.copy(snackbarMessage = RecentSnackbarMessage.Text(result.error.userMessage)) }
        }
    }

    fun dismissBulkSummary() {
        _uiState.update { it.copy(bulkSummary = null) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
