package licenta.mihai.aicontractriskanalyser.data.remote

interface BackendApi {
    suspend fun uploadContract(request: UploadContractRequestDto): ContractRecordDto
    suspend fun analyzeContract(contractId: String, request: AnalyzeContractRequestDto): ContractRecordDto
    suspend fun listContracts(): List<ContractRecordDto>
    suspend fun upsertContract(contract: ContractRecordDto)
    suspend fun getContract(contractId: String): ContractRecordDto?
    suspend fun deleteContract(contractId: String)

    suspend fun listRules(): List<CustomRuleDto>
    suspend fun upsertRule(rule: CustomRuleDto)
    suspend fun updateRuleEnabled(ruleId: String, enabled: Boolean)
}
