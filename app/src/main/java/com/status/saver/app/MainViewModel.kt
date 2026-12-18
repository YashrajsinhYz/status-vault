package com.status.saver.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.status.saver.domain.model.ThemeMode
import com.status.saver.domain.model.UserPreferences
import com.status.saver.domain.repository.PreferencesRepository
import com.status.saver.domain.repository.StatusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainAppState(
    val isReady: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedOnboarding: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    preferencesRepository: PreferencesRepository,
    private val statusRepository: StatusRepository
) : ViewModel() {

    val appState: StateFlow<MainAppState> = preferencesRepository.preferencesFlow
        .map { prefs: UserPreferences ->
            val storage = statusRepository.getStorageStatus()
            val canEnterMain = prefs.onboardingCompleted && storage.isStatusesFolderAccessible
            MainAppState(
                isReady = true,
                themeMode = prefs.themeMode,
                hasCompletedOnboarding = canEnterMain
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainAppState()
        )
}
