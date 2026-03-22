package licenta.mihai.aicontractriskanalyser.domain.service

import licenta.mihai.aicontractriskanalyser.domain.model.AiSuggestion
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseAnalysis
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.MissingClause
import licenta.mihai.aicontractriskanalyser.domain.model.RiskScore
import licenta.mihai.aicontractriskanalyser.domain.model.RuleAlert

interface PdfTextExtractor {
    suspend fun extractText(uri: String): String
}

interface ClauseDetector {
    fun detectClauses(contractText: String): List<ClauseAnalysis>
}

interface MissingClauseDetector {
    fun detectMissingClauses(contractText: String, detectedClauses: List<ClauseAnalysis>): List<MissingClause>
}

interface RiskScorer {
    fun score(
        contractText: String,
        detectedClauses: List<ClauseAnalysis>,
        missingClauses: List<MissingClause>,
        ruleAlerts: List<RuleAlert>,
    ): RiskScore
}

interface SuggestionGenerator {
    fun generate(
        contractText: String,
        riskScore: RiskScore,
        missingClauses: List<MissingClause>,
        ruleAlerts: List<RuleAlert>,
    ): List<AiSuggestion>
}

interface RuleEngine {
    fun evaluateRules(
        contractText: String,
        detectedClauses: List<ClauseAnalysis>,
        rules: List<CustomRule>,
    ): List<RuleAlert>
}

