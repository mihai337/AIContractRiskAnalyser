package licenta.mihai.aicontractriskanalyser.feature.contracts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractsUseCase

data class ContractsUiState(
    val contracts: List<ContractRecord> = emptyList(),
)

class ContractsViewModel(
    observeContractsUseCase: ObserveContractsUseCase,
) : ViewModel() {
    val uiState: StateFlow<ContractsUiState> = observeContractsUseCase()
        .map { ContractsUiState(contracts = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContractsUiState(),
        )
}

