package licenta.mihai.aicontractriskanalyser.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ExtractTextRequestDto(
    val fileName: String,
    val mimeType: String,
    val base64Content: String,
)

@Serializable
data class UploadContractRequestDto(
    val fileName: String,
    val sourceUri: String,
    val mimeType: String,
    val base64Content: String,
)

@Serializable
data class AnalyzeContractRequestDto(
    val selectedRuleIds: List<String>,
)

@Serializable
data class ExtractTextResponseDto(
    val text: String,
    val extractionEngine: String = "unknown",
    val containsScannedPages: Boolean = false,
)

@Serializable
data class ContractRecordDto(
    val id: String,
    val fileName: String,
    val sourceUri: String,
    val uploadedAtEpochSeconds: Long,
    val status: String,
    val analysis: ContractAnalysisDto? = null,
    val selectedRuleIds: List<String> = emptyList(),
)

@Serializable
data class ContractAnalysisDto(
    val detectedClauses: List<ClauseAnalysisDto>,
    val missingClauses: List<MissingClauseDto>,
    val riskScore: RiskScoreDto,
    val aiSuggestions: List<AiSuggestionDto>,
    val ruleAlerts: List<RuleAlertDto>,
    val clauseInsights: List<ClauseInsightDto> = emptyList(),
    val generatedAtEpochSeconds: Long,
    val contractType: String? = null,
    val contractTypeConfidence: Double? = null,
    val isContract: Boolean? = null,
    val nonContractReason: String? = null,
)

@Serializable
data class ClauseInsightDto(
    val clauseId: String,
    val riskLevel: String,
    val riskScore: Int,
    val confidence: Double,
    val summary: String,
    val recommendation: String,
    val issues: List<ClauseIssueDto> = emptyList(),
    val evidence: List<RetrievalEvidenceDto> = emptyList(),
)

@Serializable
data class ClauseIssueDto(
    val issueType: String,
    val severity: String,
    val explanation: String,
    val highlightedText: String,
)

@Serializable
data class RetrievalEvidenceDto(
    val clauseId: String,
    val contractId: String,
    val clauseType: String,
    val snippet: String,
    val distance: Double,
)

@Serializable
data class ClauseAnalysisDto(
    val id: String,
    val type: String,
    val title: String,
    val snippet: String,
    val confidence: Double,
    val riskLevel: String,
)

@Serializable
data class MissingClauseDto(
    val type: String,
    val reason: String,
    val severity: String,
)

@Serializable
data class AiSuggestionDto(
    val id: String,
    val title: String,
    val description: String,
    val priority: String,
)

@Serializable
data class RuleAlertDto(
    val ruleId: String,
    val title: String,
    val description: String,
    val severity: String,
)

@Serializable
data class RiskScoreDto(
    val overallScore: Int,
    val riskLevel: String,
    val rationale: List<String>,
)

@Serializable
data class CustomRuleDto(
    val id: String,
    val name: String,
    val description: String,
    val requiredClause: String? = null,
    val keyword: String? = null,
    val severity: String,
    val enabled: Boolean,
)
