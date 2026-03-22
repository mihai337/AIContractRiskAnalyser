package licenta.mihai.aicontractriskanalyser.data.remote

interface BackendApi {
    suspend fun extractText(idToken: String, request: ExtractTextRequestDto): ExtractTextResponseDto
    suspend fun listContracts(idToken: String): List<ContractRecordDto>
    suspend fun upsertContract(idToken: String, contract: ContractRecordDto)
    suspend fun getContract(idToken: String, contractId: String): ContractRecordDto?

    suspend fun listRules(idToken: String): List<CustomRuleDto>
    suspend fun upsertRule(idToken: String, rule: CustomRuleDto)
    suspend fun updateRuleEnabled(idToken: String, ruleId: String, enabled: Boolean)
}

