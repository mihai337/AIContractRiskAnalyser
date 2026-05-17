package licenta.mihai.aicontractriskanalyser.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository

class InMemoryRuleRepository : RuleRepository {
    private val rules = MutableStateFlow(defaultRules())

    override fun observeRules(): Flow<List<CustomRule>> = rules

    override suspend fun saveRule(rule: CustomRule) {
        rules.value = rules.value.filterNot { it.id == rule.id } + rule
    }

    override suspend fun toggleRule(ruleId: String, enabled: Boolean) {
        rules.value = rules.value.map { existing ->
            if (existing.id == ruleId) {
                existing.copy(enabled = enabled)
            } else {
                existing
            }
        }
    }

    override suspend fun getEnabledRules(): List<CustomRule> = rules.value.filter { it.enabled }

    private companion object {
        fun defaultRules(): List<CustomRule> {
            return listOf(
                CustomRule(
                    name = "Mandatory Termination Clause",
                    description = "Flags contracts that do not include a termination clause.",
                    requiredClause = ClauseType.TERMINATION,
                    severity = RiskLevel.HIGH,
                ),
                CustomRule(
                    name = "Unlimited Liability Check",
                    description = "Searches for terms that suggest unlimited liability.",
                    keyword = "unlimited liability",
                    severity = RiskLevel.CRITICAL,
                ),
                CustomRule(
                    name = "Data Protection Requirement",
                    description = "Ensures data processing agreements mention privacy obligations.",
                    requiredClause = ClauseType.DATA_PROTECTION,
                    severity = RiskLevel.HIGH,
                ),
            )
        }
    }
}
