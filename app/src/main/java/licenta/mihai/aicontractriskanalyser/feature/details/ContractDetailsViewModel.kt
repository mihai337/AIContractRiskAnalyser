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
import licenta.mihai.aicontractriskanalyser.core.error.toUserMessage
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractRequest
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase

data class ContractDetailsUiState(
    val contract: ContractRecord? = null,
    val availableRules: List<CustomRule> = emptyList(),
    val selectedRuleIds: Set<String> = emptySet(),
    val isAnalyzing: Boolean = false,
    val errorMessage: String? = null,
)

class ContractDetailsViewModel(
    private val contractId: String,
    observeContractDetailsUseCase: ObserveContractDetailsUseCase,
    observeRulesUseCase: ObserveRulesUseCase,
    private val analyzeContractUseCase: AnalyzeContractUseCase,
) : ViewModel() {
    private val selectedRuleIds = MutableStateFlow<Set<String>?>(null)
    private val isAnalyzing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ContractDetailsUiState> = combine(
        observeContractDetailsUseCase(contractId),
        observeRulesUseCase(),
        selectedRuleIds,
        isAnalyzing,
        errorMessage,
    ) { contract, rules, selected, analyzing, error ->
        val defaults = rules.filter { it.enabled }.map { it.id }.toSet()
        val savedSelection = contract?.selectedRuleIds?.toSet().orEmpty()
        val effectiveSelection = selected ?: savedSelection.ifEmpty { defaults }
        ContractDetailsUiState(
            contract = contract,
            availableRules = rules,
            selectedRuleIds = effectiveSelection,
            isAnalyzing = analyzing,
            errorMessage = error,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContractDetailsUiState(),
        )

    fun toggleRuleSelection(ruleId: String, selected: Boolean) {
        selectedRuleIds.update { current ->
            val base = current ?: uiState.value.selectedRuleIds
            if (selected) base + ruleId else base - ruleId
        }
    }

    fun analyzeContract() {
        viewModelScope.launch {
            isAnalyzing.value = true
            errorMessage.value = null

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
}
