package licenta.mihai.aicontractriskanalyser.data.remote

interface BackendApi {
    suspend fun extractText(request: ExtractTextRequestDto): ExtractTextResponseDto
    suspend fun listContracts(): List<ContractRecordDto>
    suspend fun upsertContract(contract: ContractRecordDto)
    suspend fun getContract(contractId: String): ContractRecordDto?

    suspend fun listRules(): List<CustomRuleDto>
    suspend fun upsertRule(rule: CustomRuleDto)
    suspend fun updateRuleEnabled(ruleId: String, enabled: Boolean)
}

