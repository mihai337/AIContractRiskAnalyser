package licenta.mihai.aicontractriskanalyser.domain.model

import java.time.Instant
import java.util.UUID

enum class ClauseType {
    CONFIDENTIALITY,
    TERMINATION,
    LIABILITY,
    PAYMENT,
    DATA_PROTECTION,
    FORCE_MAJEURE,
    GOVERNING_LAW,
    INTELLECTUAL_PROPERTY,
    DISPUTE_RESOLUTION,
    OTHER
}

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

data class ClauseAnalysis(
    val id: String = UUID.randomUUID().toString(),
    val type: ClauseType,
    val title: String,
    val snippet: String,
    val confidence: Double,
    val riskLevel: RiskLevel,
)

data class MissingClause(
    val type: ClauseType,
    val reason: String,
    val severity: RiskLevel,
)

data class AiSuggestion(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val priority: RiskLevel,
)

data class RuleAlert(
    val ruleId: String,
    val title: String,
    val description: String,
    val severity: RiskLevel,
)

data class RiskScore(
    val overallScore: Int,
    val riskLevel: RiskLevel,
    val rationale: List<String>,
)

data class ClauseInsight(
    val clauseId: String,
    val riskLevel: RiskLevel,
    val riskScore: Int,
    val confidence: Double,
    val summary: String,
    val recommendation: String,
    val issues: List<ClauseIssue>,
    val evidence: List<RetrievalEvidence>,
)

data class ClauseIssue(
    val issueType: String,
    val severity: RiskLevel,
    val explanation: String,
    val highlightedText: String,
)

data class RetrievalEvidence(
    val clauseId: String,
    val contractId: String,
    val clauseType: String,
    val snippet: String,
    val distance: Double,
)

data class ContractAnalysisResult(
    val detectedClauses: List<ClauseAnalysis>,
    val missingClauses: List<MissingClause>,
    val riskScore: RiskScore,
    val aiSuggestions: List<AiSuggestion>,
    val ruleAlerts: List<RuleAlert>,
    val clauseInsights: List<ClauseInsight> = emptyList(),
    val generatedAt: Instant = Instant.now(),
    val contractType: String = "UNKNOWN",
    val contractTypeConfidence: Double = 0.0,
    val isContract: Boolean = true,
    val nonContractReason: String? = null,
)

enum class AnalysisStatus {
    PENDING,
    ANALYZED,
    FAILED
}

data class ContractRecord(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val sourceUri: String,
    val uploadedAt: Instant = Instant.now(),
    val status: AnalysisStatus = AnalysisStatus.PENDING,
    val analysisResult: ContractAnalysisResult? = null,
    val selectedRuleIds: List<String> = emptyList(),
)

data class CustomRule(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val requiredClause: ClauseType? = null,
    val keyword: String? = null,
    val severity: RiskLevel = RiskLevel.MEDIUM,
    val enabled: Boolean = true,
)
