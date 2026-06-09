package licenta.mihai.aicontractriskanalyser.domain.repository

import kotlinx.coroutines.flow.Flow
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule

interface ContractRepository {
    fun observeContracts(): Flow<List<ContractRecord>>
    fun observeContract(contractId: String): Flow<ContractRecord?>
    suspend fun saveContract(contractRecord: ContractRecord)
    suspend fun replaceContracts(contracts: List<ContractRecord>)
    suspend fun getContract(contractId: String): ContractRecord?
    suspend fun uploadContract(fileName: String, sourceUri: String): ContractRecord
    suspend fun analyzeContract(contractId: String, selectedRuleIds: List<String>): ContractRecord
    suspend fun deleteContract(contractId: String)
    suspend fun refreshContracts()
}

interface RuleRepository {
    fun observeRules(): Flow<List<CustomRule>>
    suspend fun saveRule(rule: CustomRule)
    suspend fun toggleRule(ruleId: String, enabled: Boolean)
    suspend fun getEnabledRules(): List<CustomRule>
}

interface AuthRepository {
    fun observeAuthState(): Flow<AuthState>
    suspend fun signInWithGoogleIdToken(idToken: String)
    suspend fun signOut()
    suspend fun getIdToken(forceRefresh: Boolean = false): String?
}
