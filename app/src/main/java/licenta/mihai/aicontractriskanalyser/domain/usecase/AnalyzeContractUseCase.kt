package licenta.mihai.aicontractriskanalyser.domain.usecase

import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository

data class AnalyzeContractRequest(
    val contractId: String,
    val selectedRuleIds: List<String>,
)

class AnalyzeContractUseCase(
    private val contractRepository: ContractRepository,
) {
    suspend operator fun invoke(request: AnalyzeContractRequest): Result<ContractRecord> {
        return runCatching {
            contractRepository.analyzeContract(
                contractId = request.contractId,
                selectedRuleIds = request.selectedRuleIds,
            )
        }
    }
}

