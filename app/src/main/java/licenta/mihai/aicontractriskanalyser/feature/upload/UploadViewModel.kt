package licenta.mihai.aicontractriskanalyser.feature.upload

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import licenta.mihai.aicontractriskanalyser.core.error.toUserMessage
import licenta.mihai.aicontractriskanalyser.domain.usecase.UploadContractRequest
import licenta.mihai.aicontractriskanalyser.domain.usecase.UploadContractUseCase

data class UploadUiState(
    val isUploading: Boolean = false,
    val lastUploadedContractId: String? = null,
    val errorMessage: String? = null,
)

class UploadViewModel(
    private val uploadContractUseCase: UploadContractUseCase,
) : ViewModel() {

    private companion object {
        private const val TAG = "UploadViewModel"
    }

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun uploadContract(fileName: String, sourceUri: String) {
        Log.d(TAG, "DBG: upload requested for fileName=$fileName, sourceUri=$sourceUri")
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, errorMessage = null) }
            Log.d(TAG, "DBG: upload started")
            runCatching {
                uploadContractUseCase(UploadContractRequest(fileName = fileName, sourceUri = sourceUri))
            }
                .onSuccess { record ->
                    Log.d(TAG, "DBG: upload succeeded contractId=${record.id}, status=${record.status}")
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            lastUploadedContractId = record.id,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    Log.e(TAG, "DBG: upload failed with error=${throwable.message}", throwable)
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            errorMessage = throwable.toUserMessage(),
                        )
                    }
                }
        }
    }

    fun consumeNavigationSignal() {
        Log.d(TAG, "DBG: navigation signal consumed")
        _uiState.update { it.copy(lastUploadedContractId = null) }
    }
}

