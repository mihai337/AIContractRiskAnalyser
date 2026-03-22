package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase

data class ContractDetailsUiState(
    val contract: ContractRecord? = null,
)

class ContractDetailsViewModel(
    contractId: String,
    observeContractDetailsUseCase: ObserveContractDetailsUseCase,
) : ViewModel() {
    val uiState: StateFlow<ContractDetailsUiState> = observeContractDetailsUseCase(contractId)
        .map { ContractDetailsUiState(contract = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContractDetailsUiState(),
        )
}

