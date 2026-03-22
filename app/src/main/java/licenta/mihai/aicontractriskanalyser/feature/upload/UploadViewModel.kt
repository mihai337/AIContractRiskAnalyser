package licenta.mihai.aicontractriskanalyser.feature.upload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import licenta.mihai.aicontractriskanalyser.core.error.toUserMessage
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractRequest
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase

data class UploadUiState(
    val isAnalyzing: Boolean = false,
    val lastAnalyzedContractId: String? = null,
    val errorMessage: String? = null,
)

class UploadViewModel(
    private val analyzeContractUseCase: AnalyzeContractUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun analyzeContract(fileName: String, sourceUri: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null) }
            val request = AnalyzeContractRequest(fileName = fileName, sourceUri = sourceUri)
            analyzeContractUseCase(request)
                .onSuccess { record ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            lastAnalyzedContractId = record.id,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            errorMessage = throwable.toUserMessage(),
                        )
                    }
                }
        }
    }

    fun consumeNavigationSignal() {
        _uiState.update { it.copy(lastAnalyzedContractId = null) }
    }
}

