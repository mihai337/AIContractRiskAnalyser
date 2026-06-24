package licenta.mihai.aicontractriskanalyser.feature.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveRuleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ToggleRuleUseCase

data class RulesUiState(
    val rules: List<CustomRule> = emptyList(),
)

class RulesViewModel(
    observeRulesUseCase: ObserveRulesUseCase,
    private val saveRuleUseCase: SaveRuleUseCase,
    private val toggleRuleUseCase: ToggleRuleUseCase,
) : ViewModel() {

    val uiState: StateFlow<RulesUiState> = observeRulesUseCase()
        .map { RulesUiState(rules = it.sortedBy { rule -> rule.name }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RulesUiState(),
        )

    fun toggleRule(ruleId: String, enabled: Boolean) {
        viewModelScope.launch {
            toggleRuleUseCase(ruleId, enabled)
        }
    }

    /**
     * Creates a rule that checks the contract for [clauseType]. If a clause of that type is
     * found it's analysed against [policy]; if not, it's reported as a missing clause.
     */
    fun addRule(name: String, clauseType: ClauseType, policy: String) {
        viewModelScope.launch {
            saveRuleUseCase(
                CustomRule(
                    name = name,
                    description = policy,
                    requiredClause = clauseType,
                    severity = RiskLevel.MEDIUM,
                )
            )
        }
    }
}


