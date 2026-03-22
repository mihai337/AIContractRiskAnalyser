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
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository

class BackendContractRepository(
    private val backendApi: BackendApi,
    private val authRepository: AuthRepository,
    private val cacheRepository: ContractRepository,
) : ContractRepository {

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

    override fun observeContracts(): Flow<List<ContractRecord>> = cacheRepository.observeContracts()

    override fun observeContract(contractId: String): Flow<ContractRecord?> = cacheRepository.observeContract(contractId)

    override suspend fun saveContract(contractRecord: ContractRecord) {
        cacheRepository.saveContract(contractRecord)
        if (authRepository.getIdToken(forceRefresh = false).isNullOrBlank()) return
        runCatching {
            backendApi.upsertContract(contractRecord.toDto())
        }
    }

    override suspend fun getContract(contractId: String): ContractRecord? {
        val local = cacheRepository.getContract(contractId)
        if (local != null) return local

        if (authRepository.getIdToken(forceRefresh = false).isNullOrBlank()) return null
        return runCatching {
            backendApi.getContract(contractId)?.toDomain()
        }.getOrNull()?.also { cacheRepository.saveContract(it) }
    }

    suspend fun refreshFromBackend() {
        if (authRepository.getIdToken(forceRefresh = false).isNullOrBlank()) return
        runCatching {
            backendApi.listContracts()
                .map { it.toDomain() }
                .forEach { cacheRepository.saveContract(it) }
        }
    }
}


