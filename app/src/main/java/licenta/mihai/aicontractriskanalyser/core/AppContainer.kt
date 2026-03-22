package licenta.mihai.aicontractriskanalyser.core

import android.content.Context
import licenta.mihai.aicontractriskanalyser.data.analysis.AndroidPdfTextExtractor
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineMissingClauseDetector
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineRuleEngine
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineSuggestionGenerator
import licenta.mihai.aicontractriskanalyser.data.analysis.KeywordClauseDetector
import licenta.mihai.aicontractriskanalyser.data.analysis.WeightedRiskScorer
import licenta.mihai.aicontractriskanalyser.data.repository.InMemoryContractRepository
import licenta.mihai.aicontractriskanalyser.data.repository.InMemoryRuleRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveRuleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ToggleRuleUseCase

class AppContainer private constructor(context: Context) {
    private val appContext = context.applicationContext

    private val contractRepository: ContractRepository = InMemoryContractRepository()
    private val ruleRepository: RuleRepository = InMemoryRuleRepository()

    val analyzeContractUseCase = AnalyzeContractUseCase(
        contractRepository = contractRepository,
        ruleRepository = ruleRepository,
        pdfTextExtractor = AndroidPdfTextExtractor(appContext.contentResolver),
        clauseDetector = KeywordClauseDetector(),
        missingClauseDetector = BaselineMissingClauseDetector(),
        riskScorer = WeightedRiskScorer(),
        suggestionGenerator = BaselineSuggestionGenerator(),
        ruleEngine = BaselineRuleEngine(),
    )

    val observeContractsUseCase = ObserveContractsUseCase(contractRepository)
    val observeContractDetailsUseCase = ObserveContractDetailsUseCase(contractRepository)
    val observeRulesUseCase = ObserveRulesUseCase(ruleRepository)
    val saveRuleUseCase = SaveRuleUseCase(ruleRepository)
    val toggleRuleUseCase = ToggleRuleUseCase(ruleRepository)

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun from(context: Context): AppContainer {
            return instance ?: synchronized(this) {
                instance ?: AppContainer(context).also { instance = it }
            }
        }
    }
}

