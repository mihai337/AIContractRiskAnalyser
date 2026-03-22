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

class ObserveContractDetailsUseCase(
    private val contractRepository: ContractRepository,
) {
    operator fun invoke(contractId: String): Flow<ContractRecord?> = contractRepository.observeContract(contractId)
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

