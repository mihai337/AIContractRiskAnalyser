package licenta.mihai.aicontractriskanalyser.domain.usecase

import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.domain.model.ContractAnalysisResult
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository
import licenta.mihai.aicontractriskanalyser.domain.service.ClauseDetector
import licenta.mihai.aicontractriskanalyser.domain.service.MissingClauseDetector
import licenta.mihai.aicontractriskanalyser.domain.service.PdfTextExtractor
import licenta.mihai.aicontractriskanalyser.domain.service.RiskScorer
import licenta.mihai.aicontractriskanalyser.domain.service.RuleEngine
import licenta.mihai.aicontractriskanalyser.domain.service.SuggestionGenerator

data class AnalyzeContractRequest(
    val fileName: String,
    val sourceUri: String,
)

class AnalyzeContractUseCase(
    private val contractRepository: ContractRepository,
    private val ruleRepository: RuleRepository,
    private val pdfTextExtractor: PdfTextExtractor,
    private val clauseDetector: ClauseDetector,
    private val missingClauseDetector: MissingClauseDetector,
    private val riskScorer: RiskScorer,
    private val suggestionGenerator: SuggestionGenerator,
    private val ruleEngine: RuleEngine,
) {
    suspend operator fun invoke(request: AnalyzeContractRequest): Result<ContractRecord> {
        return runCatching {
            val contractText = pdfTextExtractor.extractText(request.sourceUri)
            val detectedClauses = clauseDetector.detectClauses(contractText)
            val enabledRules = ruleRepository.getEnabledRules()
            val ruleAlerts = ruleEngine.evaluateRules(contractText, detectedClauses, enabledRules)
            val missingClauses = missingClauseDetector.detectMissingClauses(contractText, detectedClauses)
            val riskScore = riskScorer.score(contractText, detectedClauses, missingClauses, ruleAlerts)
            val suggestions = suggestionGenerator.generate(contractText, riskScore, missingClauses, ruleAlerts)

            val result = ContractAnalysisResult(
                detectedClauses = detectedClauses,
                missingClauses = missingClauses,
                riskScore = riskScore,
                aiSuggestions = suggestions,
                ruleAlerts = ruleAlerts,
            )

            ContractRecord(
                fileName = request.fileName,
                sourceUri = request.sourceUri,
                status = AnalysisStatus.ANALYZED,
                analysisResult = result,
            ).also { contractRepository.saveContract(it) }
        }.recoverCatching { error ->
            val failedRecord = ContractRecord(
                fileName = request.fileName,
                sourceUri = request.sourceUri,
                status = AnalysisStatus.FAILED,
                analysisResult = null,
            )
            contractRepository.saveContract(failedRecord)
            throw error
        }
    }
}

