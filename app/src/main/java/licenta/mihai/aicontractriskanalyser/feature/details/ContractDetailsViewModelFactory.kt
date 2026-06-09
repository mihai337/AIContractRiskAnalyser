package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.DeleteContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveContractUseCase

class ContractDetailsViewModelFactory(
    private val contractId: String,
    private val observeContractDetailsUseCase: ObserveContractDetailsUseCase,
    private val observeRulesUseCase: ObserveRulesUseCase,
    private val analyzeContractUseCase: AnalyzeContractUseCase,
    private val deleteContractUseCase: DeleteContractUseCase,
    private val saveContractUseCase: SaveContractUseCase,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ContractDetailsViewModel(
            contractId = contractId,
            observeContractDetailsUseCase = observeContractDetailsUseCase,
            observeRulesUseCase = observeRulesUseCase,
            analyzeContractUseCase = analyzeContractUseCase,
            deleteContractUseCase = deleteContractUseCase,
            saveContractUseCase = saveContractUseCase,
        ) as T
    }
}
