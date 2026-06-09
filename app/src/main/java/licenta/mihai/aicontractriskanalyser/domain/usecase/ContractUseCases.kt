package licenta.mihai.aicontractriskanalyser.domain.usecase

import kotlinx.coroutines.flow.Flow
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository

class ObserveContractsUseCase(
    private val contractRepository: ContractRepository,
) {
    operator fun invoke(): Flow<List<ContractRecord>> = contractRepository.observeContracts()
}

class RefreshContractsUseCase(
    private val contractRepository: ContractRepository,
) {
    suspend operator fun invoke() = contractRepository.refreshContracts()
}

class ObserveContractDetailsUseCase(
    private val contractRepository: ContractRepository,
) {
    operator fun invoke(contractId: String): Flow<ContractRecord?> = contractRepository.observeContract(contractId)
}

data class UploadContractRequest(
    val fileName: String,
    val sourceUri: String,
)

class UploadContractUseCase(
    private val contractRepository: ContractRepository,
) {
    suspend operator fun invoke(request: UploadContractRequest): ContractRecord {
        return contractRepository.uploadContract(
            fileName = request.fileName,
            sourceUri = request.sourceUri,
        )
    }
}

class ObserveRulesUseCase(
    private val ruleRepository: RuleRepository,
) {
    operator fun invoke(): Flow<List<CustomRule>> = ruleRepository.observeRules()
}

class SaveRuleUseCase(
    private val ruleRepository: RuleRepository,
) {
    suspend operator fun invoke(rule: CustomRule) = ruleRepository.saveRule(rule)
}

class ToggleRuleUseCase(
    private val ruleRepository: RuleRepository,
) {
    suspend operator fun invoke(ruleId: String, enabled: Boolean) =
        ruleRepository.toggleRule(ruleId, enabled)
}

class DeleteContractUseCase(
    private val contractRepository: ContractRepository,
) {
    suspend operator fun invoke(contractId: String) = contractRepository.deleteContract(contractId)
}

class SaveContractUseCase(
    private val contractRepository: ContractRepository,
) {
    suspend operator fun invoke(contract: ContractRecord) = contractRepository.saveContract(contract)
}
