package licenta.mihai.aicontractriskanalyser.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import java.net.URLConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import licenta.mihai.aicontractriskanalyser.data.remote.BackendApi
import licenta.mihai.aicontractriskanalyser.data.remote.AnalyzeContractRequestDto
import licenta.mihai.aicontractriskanalyser.data.remote.UploadContractRequestDto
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
    private val contentResolver: ContentResolver,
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

        cacheRepository.saveContract(uploaded)
        return uploaded
    }

    override suspend fun analyzeContract(contractId: String, selectedRuleIds: List<String>): ContractRecord {
        require(authRepository.getIdToken(forceRefresh = false) != null) {
            "You must be signed in to analyze a contract."
        }

        val analyzed = backendApi.analyzeContract(
            contractId = contractId,
            request = AnalyzeContractRequestDto(selectedRuleIds = selectedRuleIds),
        ).toDomain()

        cacheRepository.saveContract(analyzed)
        return analyzed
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
