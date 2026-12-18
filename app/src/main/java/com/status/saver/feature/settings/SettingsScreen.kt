package com.status.saver.feature.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import coil.ImageLoader
import com.status.saver.BuildConfig
import com.status.saver.core.common.AppResult
import com.status.saver.core.common.FormatUtils
import com.status.saver.core.designsystem.AppShapes
import com.status.saver.core.designsystem.AppSpacing
import com.status.saver.core.designsystem.SectionHeader
import com.status.saver.core.designsystem.StatusVaultThemeDefaults
import com.status.saver.data.datasource.WhatsAppStatusDataSource
import com.status.saver.domain.model.SortOrder
import com.status.saver.domain.model.StorageStatus
import com.status.saver.domain.model.ThemeMode
import com.status.saver.domain.model.UserPreferences
import com.status.saver.domain.repository.PreferencesRepository
import com.status.saver.domain.repository.SavedMediaRepository
import com.status.saver.domain.repository.StatusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val storageStatus: StorageStatus? = null,
    val totalSavedBytes: Long = 0L,
    val snackbarMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val statusRepository: StatusRepository,
    private val savedMediaRepository: SavedMediaRepository,
    private val imageLoader: ImageLoader
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
                refreshStorageInfo()
            }
        }
    }

    fun refreshStorageInfo() {
        viewModelScope.launch {
            val status = statusRepository.getStorageStatus()
            val bytes = savedMediaRepository.getTotalSavedSizeBytes()
            _uiState.update { it.copy(storageStatus = status, totalSavedBytes = bytes) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDefaultSortOrder(order: SortOrder) {
        viewModelScope.launch { preferencesRepository.setDefaultSortOrder(order) }
    }

    fun onFolderSelected(uri: Uri?) {
        if (uri == null) return
        val source = _uiState.value.preferences.activeSource
        viewModelScope.launch {
            when (val result = statusRepository.validateAndPersistTreeUri(uri.toString(), source)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            storageStatus = result.data,
                            snackbarMessage = "Folder updated successfully"
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(snackbarMessage = result.error.userMessage) }
                }
            }
        }
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    fun clearThumbnailCache() {
        viewModelScope.launch {
            imageLoader.memoryCache?.clear()
            imageLoader.diskCache?.clear()
            context.cacheDir.resolve("media_thumbnails").deleteRecursively()
            _uiState.update { it.copy(snackbarMessage = "Thumbnail cache cleared") }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        viewModel.onFolderSelected(uri)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            item {
                SectionHeader("Appearance")
                SettingsCard {
                    SettingsRow(
                        icon = Icons.Rounded.Palette,
                        title = "Theme",
                        subtitle = uiState.preferences.themeMode.label,
                        onClick = { showThemeDialog = true }
                    )
                }
            }

            item {
                SectionHeader("Storage")
                SettingsCard {
                    val status = uiState.storageStatus
                    SettingsRow(
                        icon = Icons.Rounded.FolderOpen,
                        title = "WhatsApp folder",
                        subtitle = when {
                            status?.isStatusesFolderAccessible == true ->
                                "Connected: ${status.displayPath ?: status.source.label}"
                            else -> "Access needed — tap to select folder"
                        },
                        onClick = {
                            folderPicker.launch(
                                WhatsAppStatusDataSource.buildInitialPickerUri(
                                    uiState.preferences.activeSource
                                )
                            )
                        }
                    )
                    HorizontalDivider(color = StatusVaultThemeDefaults.extendedColors.border)
                    SettingsRow(
                        icon = Icons.Rounded.Storage,
                        title = "Saved media usage",
                        subtitle = FormatUtils.formatFileSize(uiState.totalSavedBytes),
                        onClick = { viewModel.refreshStorageInfo() }
                    )
                    HorizontalDivider(color = StatusVaultThemeDefaults.extendedColors.border)
                    SettingsRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "Clear thumbnail cache",
                        subtitle = "Free temporary preview storage",
                        onClick = { viewModel.clearThumbnailCache() }
                    )
                }
            }

            item {
                SectionHeader("Preferences")
                SettingsCard {
                    SettingsRow(
                        icon = Icons.AutoMirrored.Rounded.Sort,
                        title = "Default sort order",
                        subtitle = uiState.preferences.defaultSortOrder.label,
                        onClick = { showSortDialog = true }
                    )
                }
            }

            item {
                SectionHeader("Privacy & About")
                SettingsCard {
                    SettingsRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = "Privacy policy",
                        subtitle = "Local-first. No accounts, ads, or media uploads.",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(color = StatusVaultThemeDefaults.extendedColors.border)
                    SettingsRow(
                        icon = Icons.Rounded.Info,
                        title = "StatusVault version",
                        subtitle = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        onClick = {}
                    )
                }
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose theme") },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setThemeMode(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.preferences.themeMode == mode,
                                onClick = {
                                    viewModel.setThemeMode(mode)
                                    showThemeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.sm))
                            Text(mode.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Close") }
            }
        )
    }

    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Default sort order") },
            text = {
                Column {
                    SortOrder.entries.forEach { order ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setDefaultSortOrder(order)
                                    showSortDialog = false
                                }
                                .padding(vertical = AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.preferences.defaultSortOrder == order,
                                onClick = {
                                    viewModel.setDefaultSortOrder(order)
                                    showSortDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.sm))
                            Text(order.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & local data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Text("• StatusVault requests read-only access only to the folder you select via Android's Storage Access Framework.")
                    Text("• Saved images are stored in Pictures/StatusVault/Images and videos in Movies/StatusVault/Videos.")
                    Text("• No account, no internet permission, no advertising SDK, and no cloud uploads.")
                    Text("• StatusVault is an independent utility and is not affiliated with WhatsApp or Meta.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = AppShapes.large,
        border = BorderStroke(1.dp, StatusVaultThemeDefaults.extendedColors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(AppSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StatusVaultThemeDefaults.extendedColors.secondaryText
            )
        }
    }
}
