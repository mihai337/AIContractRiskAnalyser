package licenta.mihai.aicontractriskanalyser.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import licenta.mihai.aicontractriskanalyser.data.remote.BackendApi
import licenta.mihai.aicontractriskanalyser.data.remote.toDomain
import licenta.mihai.aicontractriskanalyser.data.remote.toDto
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository

class BackendRuleRepository(
    private val backendApi: BackendApi,
    private val authRepository: AuthRepository,
    private val cacheRepository: RuleRepository,
) : RuleRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch {
            authRepository.observeAuthState().collectLatest { state ->
                if (state is AuthState.SignedIn) {
                    refreshFromBackend()
                }
            }
        }
    }

    override fun observeRules(): Flow<List<CustomRule>> = cacheRepository.observeRules()

    override suspend fun saveRule(rule: CustomRule) {
        cacheRepository.saveRule(rule)
        val idToken = authRepository.getIdToken() ?: return
        runCatching {
            backendApi.upsertRule(idToken, rule.toDto())
        }
    }

    override suspend fun toggleRule(ruleId: String, enabled: Boolean) {
        cacheRepository.toggleRule(ruleId, enabled)
        val idToken = authRepository.getIdToken() ?: return
        runCatching {
            backendApi.updateRuleEnabled(idToken, ruleId, enabled)
        }
    }

    override suspend fun getEnabledRules(): List<CustomRule> = cacheRepository.getEnabledRules()

    suspend fun refreshFromBackend() {
        val idToken = authRepository.getIdToken() ?: return
        runCatching {
            backendApi.listRules(idToken)
                .map { it.toDomain() }
                .forEach { cacheRepository.saveRule(it) }
        }
    }
}


