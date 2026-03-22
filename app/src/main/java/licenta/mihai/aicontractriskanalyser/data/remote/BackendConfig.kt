package licenta.mihai.aicontractriskanalyser.data.remote

import licenta.mihai.aicontractriskanalyser.BuildConfig

object BackendConfig {
    const val API_VERSION = "v1"
    val BASE_URL: String = BuildConfig.BACKEND_BASE_URL.trimEnd('/')
}

object BackendEndpoints {
    private val root = "${BackendConfig.BASE_URL}/${BackendConfig.API_VERSION}"

    val EXTRACT_TEXT = "$root/contracts/extract-text"
    val CONTRACTS = "$root/contracts"
    fun contractById(contractId: String): String = "$CONTRACTS/$contractId"

    val RULES = "$root/rules"
    fun ruleById(ruleId: String): String = "$RULES/$ruleId"
}


