package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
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
    private val selectedRuleIds = MutableStateFlow<Set<String>>(emptySet())
    private val isAnalyzing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ContractDetailsUiState> = combine(
        observeContractDetailsUseCase(contractId),
        observeRulesUseCase(),
        selectedRuleIds,
        isAnalyzing,
        errorMessage,
    ) { contract, rules, selected, analyzing, error ->
        val effectiveSelection = if (selected.isEmpty()) {
            rules.filter { it.enabled }.map { it.id }.toSet()
        } else {
            selected
        }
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
            if (selected) current + ruleId else current - ruleId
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

