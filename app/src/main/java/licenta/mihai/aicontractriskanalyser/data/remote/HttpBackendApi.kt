package licenta.mihai.aicontractriskanalyser.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class HttpBackendApi(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
) : BackendApi {

    override suspend fun uploadContract(request: UploadContractRequestDto): ContractRecordDto {
        val requestJson = json.encodeToString(UploadContractRequestDto.serializer(), request)
        return postAndDecode(
            url = BackendEndpoints.CONTRACT_UPLOAD,
            requestJson = requestJson,
            deserializer = ContractRecordDto.serializer(),
        )
    }

    override suspend fun startAnalysis(
        contractId: String,
        request: AnalyzeContractRequestDto,
    ) {
        val requestJson = json.encodeToString(AnalyzeContractRequestDto.serializer(), request)
        // Fire-and-forget: the backend runs the analysis asynchronously (202 Accepted)
        // and the result is picked up by a later contract refresh.
        postAndIgnoreBody(
            url = BackendEndpoints.contractAnalysisJobs(contractId),
            requestJson = requestJson,
        )
    }

    override suspend fun listContracts(): List<ContractRecordDto> {
        return get(
            url = BackendEndpoints.CONTRACTS,
            deserializer = ListSerializer(ContractRecordDto.serializer()),
        )
    }

    override suspend fun upsertContract(contract: ContractRecordDto) {
        val requestJson = json.encodeToString(ContractRecordDto.serializer(), contract)
        postAndIgnoreBody(
            url = BackendEndpoints.contractById(contract.id),
            requestJson = requestJson,
        )
    }

    override suspend fun getContract(contractId: String): ContractRecordDto? {
        return try {
            get(
                url = BackendEndpoints.contractById(contractId),
                deserializer = ContractRecordDto.serializer(),
            )
        } catch (error: BackendApiException.Client) {
            if (error.statusCode == 404) {
                null
            } else {
                throw error
            }
        }
    }

    override suspend fun listRules(): List<CustomRuleDto> {
        return get(
            url = BackendEndpoints.RULES,
            deserializer = ListSerializer(CustomRuleDto.serializer()),
        )
    }

    override suspend fun upsertRule(rule: CustomRuleDto) {
        val requestJson = json.encodeToString(CustomRuleDto.serializer(), rule)
        postAndIgnoreBody(
            url = BackendEndpoints.ruleById(rule.id),
            requestJson = requestJson,
        )
    }

    override suspend fun updateRuleEnabled(ruleId: String, enabled: Boolean) {
        val requestJson = json.encodeToString(
            JsonObject.serializer(),
            buildJsonObject { put("enabled", enabled) },
        )
        postAndIgnoreBody(
            url = "${BackendEndpoints.ruleById(ruleId)}/enabled",
            requestJson = requestJson,
        )
    }

    override suspend fun deleteContract(contractId: String) {
        deleteAndIgnoreBody(
            url = BackendEndpoints.contractById(contractId),
        )
    }

    private suspend fun <T> get(
        url: String,
        deserializer: DeserializationStrategy<T>,
    ): T = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        executeAndDecode(request, url, deserializer)
    }

    private suspend fun <ResponseBody> postAndDecode(
        url: String,
        requestJson: String,
        deserializer: DeserializationStrategy<ResponseBody>,
    ): ResponseBody = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .post(requestJson.toRequestBody("application/json".toMediaType()))
            .build()

        executeAndDecode(request, url, deserializer)
    }

    private suspend fun postAndIgnoreBody(
        url: String,
        requestJson: String,
    ) {
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .post(requestJson.toRequestBody("application/json".toMediaType()))
                .build()

            executeWithoutBody(request, url)
        }
    }

    private suspend fun deleteAndIgnoreBody(url: String) {
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .delete()
                .build()

            executeWithoutBody(request, url)
        }
    }

    private fun <T> executeAndDecode(
        request: Request,
        endpoint: String,
        deserializer: DeserializationStrategy<T>,
    ): T {
        val rawBody = executeAndGetBody(request, endpoint)
        if (rawBody.isBlank()) {
            throw BackendApiException.Serialization(endpoint, IllegalStateException("Empty response body"))
        }
        return try {
            json.decodeFromString(deserializer, rawBody)
        } catch (error: SerializationException) {
            throw BackendApiException.Serialization(endpoint, error)
        }
    }

    private fun executeWithoutBody(
        request: Request,
        endpoint: String,
    ) {
        executeAndGetBody(request, endpoint)
    }

    private fun executeAndGetBody(
        request: Request,
        endpoint: String,
    ): String {
        val response = try {
            okHttpClient.newCall(request).execute()
        } catch (error: IOException) {
            throw BackendApiException.Network(endpoint, error)
        }

        response.use {
            val body = it.body?.string().orEmpty()
            if (it.isSuccessful) {
                return body
            }
            throw mapError(endpoint, it.code, body)
        }
    }

    private fun mapError(endpoint: String, statusCode: Int, rawBody: String): BackendApiException {
        val payload = runCatching {
            json.decodeFromString(BackendErrorPayload.serializer(), rawBody)
        }.getOrNull()

        return when (statusCode) {
            400, 422 -> BackendApiException.Validation(endpoint, payload?.code, payload?.message)
            401, 403 -> BackendApiException.Unauthorized(endpoint, payload?.code, payload?.message)
            429 -> BackendApiException.RateLimited(endpoint, payload?.code, payload?.message)
            in 500..599 -> BackendApiException.Server(endpoint, statusCode, payload?.code, payload?.message)
            else -> BackendApiException.Client(endpoint, statusCode, payload?.code, payload?.message)
        }
    }
}

@kotlinx.serialization.Serializable
private data class BackendErrorPayload(
    val code: String? = null,
    val message: String? = null,
)
