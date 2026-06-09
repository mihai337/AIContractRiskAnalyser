package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import licenta.mihai.aicontractriskanalyser.core.error.toUserMessage
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractRequest
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.DeleteContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveContractUseCase

data class ContractDetailsUiState(
    val contract: ContractRecord? = null,
    val availableRules: List<CustomRule> = emptyList(),
    val selectedRuleIds: Set<String> = emptySet(),
    val isAnalyzing: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface ContractDetailsEvent {
    data object NavigateBack : ContractDetailsEvent
}

class ContractDetailsViewModel(
    private val contractId: String,
    observeContractDetailsUseCase: ObserveContractDetailsUseCase,
    observeRulesUseCase: ObserveRulesUseCase,
    private val analyzeContractUseCase: AnalyzeContractUseCase,
    private val deleteContractUseCase: DeleteContractUseCase,
    private val saveContractUseCase: SaveContractUseCase,
) : ViewModel() {
    private val selectedRuleIds = MutableStateFlow<Set<String>?>(null)
    private val isAnalyzing = MutableStateFlow(false)
    private val isDeleting = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val flags = combine(isAnalyzing, isDeleting, errorMessage) { analyzing, deleting, error ->
        Triple(analyzing, deleting, error)
    }

    val uiState: StateFlow<ContractDetailsUiState> = combine(
        observeContractDetailsUseCase(contractId),
        observeRulesUseCase(),
        selectedRuleIds,
        flags,
    ) { contract, rules, selected, flags ->
        val (analyzing, deleting, error) = flags
        val defaults = rules.filter { it.enabled }.map { it.id }.toSet()
        val savedSelection = contract?.selectedRuleIds?.toSet().orEmpty()
        val effectiveSelection = selected ?: savedSelection.ifEmpty { defaults }
        ContractDetailsUiState(
            contract = contract,
            availableRules = rules,
            selectedRuleIds = effectiveSelection,
            isAnalyzing = analyzing,
            isDeleting = deleting,
            errorMessage = error,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContractDetailsUiState(),
        )

    private val eventsChannel = Channel<ContractDetailsEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    fun toggleRuleSelection(ruleId: String, selected: Boolean) {
        val updatedSelection = if (selected) {
            uiState.value.selectedRuleIds + ruleId
        } else {
            uiState.value.selectedRuleIds - ruleId
        }
        selectedRuleIds.value = updatedSelection
        viewModelScope.launch {
            val contract = uiState.value.contract ?: return@launch
            saveContractUseCase(contract.copy(selectedRuleIds = updatedSelection.toList()))
        }
    }

    fun analyzeContract() {
        viewModelScope.launch {
            isAnalyzing.value = true
            errorMessage.value = null
            eventsChannel.trySend(ContractDetailsEvent.NavigateBack)

            analyzeContractUseCase(
                AnalyzeContractRequest(
                    contractId = contractId,
                    selectedRuleIds = uiState.value.selectedRuleIds.toList(),
                )
            ).onFailure { throwable ->
                errorMessage.value = throwable.toUserMessage()
            }

            isAnalyzing.value = false
        }
    }

    fun deleteContract() {
        viewModelScope.launch {
            isDeleting.value = true
            errorMessage.value = null

            runCatching { deleteContractUseCase(contractId) }
                .onFailure { throwable -> errorMessage.value = throwable.toUserMessage() }
                .onSuccess { eventsChannel.trySend(ContractDetailsEvent.NavigateBack) }

            isDeleting.value = false
        }
    }
}
