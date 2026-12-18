package com.status.saver.feature.onboarding

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.status.saver.core.common.AppResult
import com.status.saver.domain.model.WhatsAppSource
import com.status.saver.domain.repository.StatusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val selectedSource: WhatsAppSource = WhatsAppSource.WHATSAPP,
    val isValidating: Boolean = false,
    val errorMessage: String? = null,
    val accessGranted: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val statusRepository: StatusRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun selectSource(source: WhatsAppSource) {
        _uiState.update { it.copy(selectedSource = source, errorMessage = null) }
    }

    fun onFolderSelected(uri: Uri?) {
        if (uri == null) {
            _uiState.update {
                it.copy(
                    isValidating = false,
                    errorMessage = "No folder was selected. Tap Grant Access when you're ready to select the WhatsApp media folder."
                )
            }
            return
        }

        val source = _uiState.value.selectedSource
        viewModelScope.launch {
            _uiState.update { it.copy(isValidating = true, errorMessage = null) }
            when (val result = statusRepository.validateAndPersistTreeUri(uri.toString(), source)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isValidating = false,
                            errorMessage = null,
                            accessGranted = true
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isValidating = false,
                            errorMessage = result.error.userMessage,
                            accessGranted = false
                        )
                    }
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
