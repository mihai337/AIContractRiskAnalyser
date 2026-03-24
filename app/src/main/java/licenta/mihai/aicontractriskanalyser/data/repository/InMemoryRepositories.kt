package licenta.mihai.aicontractriskanalyser.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository

class InMemoryContractRepository : ContractRepository {
    private val contracts = MutableStateFlow<List<ContractRecord>>(emptyList())

    override fun observeContracts(): Flow<List<ContractRecord>> = contracts

    override fun observeContract(contractId: String): Flow<ContractRecord?> {
        return contracts.map { items -> items.firstOrNull { it.id == contractId } }
    }

    override suspend fun saveContract(contractRecord: ContractRecord) {
        contracts.value = contracts.value
            .filterNot { it.id == contractRecord.id }
            .plus(contractRecord)
            .sortedByDescending { it.uploadedAt }
    }

    override suspend fun getContract(contractId: String): ContractRecord? {
        return contracts.value.firstOrNull { it.id == contractId }
    }

    override suspend fun uploadContract(fileName: String, sourceUri: String): ContractRecord {
        val record = ContractRecord(
            fileName = fileName,
            sourceUri = sourceUri,
            status = AnalysisStatus.PENDING,
            analysisResult = null,
        )
        saveContract(record)
        return record
    }

    override suspend fun analyzeContract(contractId: String, selectedRuleIds: List<String>): ContractRecord {
        val existing = getContract(contractId)
            ?: error("Contract not found: $contractId")
        val updated = existing.copy(status = AnalysisStatus.ANALYZED)
        saveContract(updated)
        return updated
    }
}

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

