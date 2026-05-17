package licenta.mihai.aicontractriskanalyser.feature.contracts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import licenta.mihai.aicontractriskanalyser.core.error.toUserMessage
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveAuthStateUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.RefreshContractsUseCase

data class ContractsUiState(
    val contracts: List<ContractRecord> = emptyList(),
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)

class ContractsViewModel(
    observeContractsUseCase: ObserveContractsUseCase,
    private val refreshContractsUseCase: RefreshContractsUseCase,
    observeAuthStateUseCase: ObserveAuthStateUseCase,
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val authState = MutableStateFlow<AuthState>(AuthState.SignedOut)

    init {
        viewModelScope.launch {
            observeAuthStateUseCase().collectLatest { state ->
                authState.value = state
                if (state is AuthState.SignedIn) {
                    refreshContracts(showIndicator = false)
                }
            }
        }
    }

    val uiState: StateFlow<ContractsUiState> = combine(
        observeContractsUseCase(),
        isRefreshing,
        errorMessage,
    ) { contracts, refreshing, error ->
        ContractsUiState(
            contracts = contracts,
            isRefreshing = refreshing,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ContractsUiState(),
    )

    fun refreshContracts() {
        refreshContracts(showIndicator = true)
    }

    private fun refreshContracts(showIndicator: Boolean) {
        viewModelScope.launch {
            if (authState.value !is AuthState.SignedIn) {
                errorMessage.value = "Please sign in to refresh contracts."
                return@launch
            }
            if (showIndicator) {
                isRefreshing.value = true
            }
            errorMessage.value = null
            runCatching { refreshContractsUseCase() }
                .onFailure { errorMessage.value = it.toUserMessage() }
            if (showIndicator) {
                isRefreshing.value = false
            }
        }
    }
}
