package licenta.mihai.aicontractriskanalyser.domain.repository

import kotlinx.coroutines.flow.Flow
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule

interface ContractRepository {
    fun observeContracts(): Flow<List<ContractRecord>>
    fun observeContract(contractId: String): Flow<ContractRecord?>
    suspend fun saveContract(contractRecord: ContractRecord)
    suspend fun getContract(contractId: String): ContractRecord?
}

interface RuleRepository {
    fun observeRules(): Flow<List<CustomRule>>
    suspend fun saveRule(rule: CustomRule)
    suspend fun toggleRule(ruleId: String, enabled: Boolean)
    suspend fun getEnabledRules(): List<CustomRule>
}

