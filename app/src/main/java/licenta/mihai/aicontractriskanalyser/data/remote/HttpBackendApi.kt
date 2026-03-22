package licenta.mihai.aicontractriskanalyser.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class HttpBackendApi(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
) : BackendApi {

    override suspend fun extractText(idToken: String, request: ExtractTextRequestDto): ExtractTextResponseDto {
        val requestJson = json.encodeToString(ExtractTextRequestDto.serializer(), request)
        return postAndDecode(
            url = BackendEndpoints.EXTRACT_TEXT,
            idToken = idToken,
            requestJson = requestJson,
            deserializer = ExtractTextResponseDto.serializer(),
        )
    }

    override suspend fun listContracts(idToken: String): List<ContractRecordDto> {
        return get(
            url = BackendEndpoints.CONTRACTS,
            idToken = idToken,
            deserializer = ListSerializer(ContractRecordDto.serializer()),
        )
    }

    override suspend fun upsertContract(idToken: String, contract: ContractRecordDto) {
        val requestJson = json.encodeToString(ContractRecordDto.serializer(), contract)
        postAndIgnoreBody(
            url = BackendEndpoints.contractById(contract.id),
            idToken = idToken,
            requestJson = requestJson,
        )
    }

    override suspend fun getContract(idToken: String, contractId: String): ContractRecordDto? {
        return try {
            get(
                url = BackendEndpoints.contractById(contractId),
                idToken = idToken,
                deserializer = ContractRecordDto.serializer(),
            )
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun listRules(idToken: String): List<CustomRuleDto> {
        return get(
            url = BackendEndpoints.RULES,
            idToken = idToken,
            deserializer = ListSerializer(CustomRuleDto.serializer()),
        )
    }

    override suspend fun upsertRule(idToken: String, rule: CustomRuleDto) {
        val requestJson = json.encodeToString(CustomRuleDto.serializer(), rule)
        postAndIgnoreBody(
            url = BackendEndpoints.ruleById(rule.id),
            idToken = idToken,
            requestJson = requestJson,
        )
    }

    override suspend fun updateRuleEnabled(idToken: String, ruleId: String, enabled: Boolean) {
        val requestJson = json.encodeToString(
            kotlinx.serialization.json.JsonObject.serializer(),
            buildJsonObject { put("enabled", enabled) },
        )
        postAndIgnoreBody(
            url = "${BackendEndpoints.ruleById(ruleId)}/enabled",
            idToken = idToken,
            requestJson = requestJson,
        )
    }

    private suspend fun <T> get(
        url: String,
        idToken: String,
        deserializer: kotlinx.serialization.DeserializationStrategy<T>,
    ): T = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $idToken")
            .get()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("Backend GET failed (${response.code}): $body")
            }
            if (body.isBlank()) {
                error("Backend GET returned empty response for $url")
            }
            json.decodeFromString(deserializer, body)
        }
    }

    private suspend fun <ResponseBody> postAndDecode(
        url: String,
        idToken: String,
        requestJson: String,
        deserializer: kotlinx.serialization.DeserializationStrategy<ResponseBody>,
    ): ResponseBody = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $idToken")
            .post(requestJson.toRequestBody("application/json".toMediaType()))
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("Backend POST failed (${response.code}): $body")
            }
            json.decodeFromString(deserializer, body)
        }
    }

    private suspend fun postAndIgnoreBody(
        url: String,
        idToken: String,
        requestJson: String,
    ) {
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $idToken")
                .post(requestJson.toRequestBody("application/json".toMediaType()))
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Backend POST failed (${response.code}): $body")
                }
            }
        }
    }
}


