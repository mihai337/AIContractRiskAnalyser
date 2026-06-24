package licenta.mihai.aicontractriskanalyser.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import java.net.URLConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import licenta.mihai.aicontractriskanalyser.data.remote.BackendApi
import licenta.mihai.aicontractriskanalyser.data.remote.AnalyzeContractRequestDto
import licenta.mihai.aicontractriskanalyser.data.remote.UploadContractRequestDto
import licenta.mihai.aicontractriskanalyser.data.remote.toDomain
import licenta.mihai.aicontractriskanalyser.data.remote.toDto
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository

class BackendContractRepository(
    private val backendApi: BackendApi,
    private val authRepository: AuthRepository,
    private val contentResolver: ContentResolver,
) : ContractRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val contracts = MutableStateFlow<List<ContractRecord>>(emptyList())

    init {
        scope.launch {
            authRepository.observeAuthState().collectLatest { state ->
                if (state is AuthState.SignedIn) {
                    runCatching { refreshFromBackend() }
                }
            }
        }
    }

    override fun observeContracts(): Flow<List<ContractRecord>> = contracts

    override fun observeContract(contractId: String): Flow<ContractRecord?> {
        return contracts.map { items -> items.firstOrNull { it.id == contractId } }
    }

    override suspend fun saveContract(contractRecord: ContractRecord) {
        contracts.value = contracts.value
            .filterNot { it.id == contractRecord.id }
            .plus(contractRecord)
            .sortedByDescending { it.uploadedAt }
        if (authRepository.getIdToken(forceRefresh = false).isNullOrBlank()) return
        runCatching {
            backendApi.upsertContract(contractRecord.toDto())
        }
    }

    override suspend fun replaceContracts(contracts: List<ContractRecord>) {
        this.contracts.value = contracts.sortedByDescending { it.uploadedAt }
    }

    override suspend fun uploadContract(fileName: String, sourceUri: String): ContractRecord {
        require(authRepository.getIdToken(forceRefresh = false) != null) {
            "You must be signed in to upload a contract."
        }

        val parsedUri = Uri.parse(sourceUri)
        val fileBytes = withContext(Dispatchers.IO) {
            contentResolver.openInputStream(parsedUri)?.use { it.readBytes() }
        } ?: error("Unable to read contract bytes from URI: $sourceUri")

        val mimeType = contentResolver.getType(parsedUri)
            ?.takeIf { it.isNotBlank() }
            ?: URLConnection.guessContentTypeFromName(fileName)
            ?: "application/pdf"

        val uploaded = backendApi.uploadContract(
            UploadContractRequestDto(
                fileName = fileName,
                sourceUri = sourceUri,
                mimeType = mimeType,
                base64Content = Base64.encodeToString(fileBytes, Base64.NO_WRAP),
            )
        ).toDomain()

        saveContract(uploaded)
        return uploaded
    }

    override suspend fun analyzeContract(contractId: String, selectedRuleIds: List<String>): ContractRecord {
        require(authRepository.getIdToken(forceRefresh = false) != null) {
            "You must be signed in to analyze a contract."
        }

        backendApi.startAnalysis(
            contractId = contractId,
            request = AnalyzeContractRequestDto(selectedRuleIds = selectedRuleIds),
        )

        val existing = contracts.value.firstOrNull { it.id == contractId }
            ?: backendApi.getContract(contractId)?.toDomain()
            ?: error("Contract not found: $contractId")

        val pending = existing.copy(
            status = AnalysisStatus.PENDING,
            analysisResult = null,
            selectedRuleIds = selectedRuleIds,
        )

        saveContract(pending)
        return pending
    }

    override suspend fun getContract(contractId: String): ContractRecord? {
        val local = contracts.value.firstOrNull { it.id == contractId }
        if (local != null) return local

        if (authRepository.getIdToken(forceRefresh = false).isNullOrBlank()) return null
        return runCatching {
            backendApi.getContract(contractId)?.toDomain()
        }.getOrNull()?.also {
            saveContract(it)
        }
    }

    override suspend fun refreshContracts() {
        refreshFromBackend()
    }

    suspend fun refreshFromBackend() {
        val refreshed = backendApi.listContracts().map { it.toDomain() }
        replaceContracts(refreshed)
    }

    override suspend fun deleteContract(contractId: String) {
        require(authRepository.getIdToken(forceRefresh = false) != null) {
            "You must be signed in to delete a contract."
        }

        backendApi.deleteContract(contractId)
        contracts.value = contracts.value.filterNot { it.id == contractId }
    }
}
