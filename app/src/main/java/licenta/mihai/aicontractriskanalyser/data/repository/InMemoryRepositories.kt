package licenta.mihai.aicontractriskanalyser.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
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
        // Rules are owned by the backend (seeded there) and loaded via refreshFromBackend().
        // Keep the local cache empty so it doesn't add stale/duplicate defaults.
        fun defaultRules(): List<CustomRule> = emptyList()
    }
}
