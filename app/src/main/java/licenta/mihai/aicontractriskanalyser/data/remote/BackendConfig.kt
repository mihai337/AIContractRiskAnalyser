package licenta.mihai.aicontractriskanalyser.data.remote

import licenta.mihai.aicontractriskanalyser.BuildConfig

enum class BackendEnvironment {
    DEV,
    STAGING,
    PROD,
}

object BackendConfig {
    const val API_VERSION = "v1"
    val BASE_URL: String = BuildConfig.BACKEND_BASE_URL.trimEnd('/')
    val ENVIRONMENT: BackendEnvironment = when (BuildConfig.BACKEND_ENV.lowercase()) {
        "prod" -> BackendEnvironment.PROD
        "staging" -> BackendEnvironment.STAGING
        else -> BackendEnvironment.DEV
    }
    val HTTP_LOGGING_ENABLED: Boolean = BuildConfig.BACKEND_HTTP_LOGGING_ENABLED
}

object BackendEndpoints {
    private val root = "${BackendConfig.BASE_URL}/${BackendConfig.API_VERSION}"

    val EXTRACT_TEXT = "$root/contracts/extract-text"
    val CONTRACT_UPLOAD = "$root/contracts/upload"
    val CONTRACTS = "$root/contracts"
    fun contractById(contractId: String): String = "$CONTRACTS/$contractId"
    fun contractAnalysisJobs(contractId: String): String = "${contractById(contractId)}/analysis-jobs"

    val RULES = "$root/rules"
    fun ruleById(ruleId: String): String = "$RULES/$ruleId"
}


