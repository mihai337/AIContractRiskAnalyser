package licenta.mihai.aicontractriskanalyser.data.analysis

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import licenta.mihai.aicontractriskanalyser.domain.model.AiSuggestion
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseAnalysis
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.MissingClause
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import licenta.mihai.aicontractriskanalyser.domain.model.RiskScore
import licenta.mihai.aicontractriskanalyser.domain.model.RuleAlert
import licenta.mihai.aicontractriskanalyser.domain.service.ClauseDetector
import licenta.mihai.aicontractriskanalyser.domain.service.MissingClauseDetector
import licenta.mihai.aicontractriskanalyser.domain.service.PdfTextExtractor
import licenta.mihai.aicontractriskanalyser.domain.service.RiskScorer
import licenta.mihai.aicontractriskanalyser.domain.service.RuleEngine
import licenta.mihai.aicontractriskanalyser.domain.service.SuggestionGenerator

class AndroidPdfTextExtractor(
    private val contentResolver: ContentResolver,
) : PdfTextExtractor {
    override suspend fun extractText(uri: String): String = withContext(Dispatchers.IO) {
        val parsedUri = Uri.parse(uri)
        val bytes = contentResolver.openInputStream(parsedUri)?.use { it.readBytes() }
            ?: error("Unable to read contract data from URI: $uri")

        // Placeholder extraction: use backend/OCR parser in production for reliable PDF text parsing.
        val candidateText = bytes.toString(Charsets.UTF_8)
        if (candidateText.contains("%PDF")) {
            """
            PDF content loaded successfully but full text extraction is not yet configured.
            Please integrate a dedicated PDF parser/OCR provider for production quality extraction.
            """.trimIndent()
        } else {
            candidateText
        }
    }
}

class KeywordClauseDetector : ClauseDetector {
    private val clauseKeywords = mapOf(
        ClauseType.CONFIDENTIALITY to listOf("confidential", "non-disclosure", "nda"),
        ClauseType.TERMINATION to listOf("termination", "terminate", "notice period"),
        ClauseType.LIABILITY to listOf("liability", "indemnity", "damages"),
        ClauseType.PAYMENT to listOf("payment", "invoice", "fee", "compensation"),
        ClauseType.DATA_PROTECTION to listOf("gdpr", "data protection", "personal data", "privacy"),
        ClauseType.FORCE_MAJEURE to listOf("force majeure", "act of god"),
        ClauseType.GOVERNING_LAW to listOf("governing law", "jurisdiction"),
        ClauseType.INTELLECTUAL_PROPERTY to listOf("intellectual property", "ip rights", "copyright"),
        ClauseType.DISPUTE_RESOLUTION to listOf("arbitration", "dispute resolution", "mediation"),
    )

    override fun detectClauses(contractText: String): List<ClauseAnalysis> {
        val normalized = contractText.lowercase()
        return clauseKeywords.mapNotNull { (type, keywords) ->
            val firstMatch = keywords.firstOrNull { normalized.contains(it) } ?: return@mapNotNull null
            ClauseAnalysis(
                type = type,
                title = type.name.replace('_', ' '),
                snippet = "Detected keyword '$firstMatch' in contract body.",
                confidence = 0.62,
                riskLevel = if (type == ClauseType.LIABILITY) RiskLevel.HIGH else RiskLevel.MEDIUM,
            )
        }
    }
}

class BaselineMissingClauseDetector : MissingClauseDetector {
    private val requiredClauses = listOf(
        ClauseType.CONFIDENTIALITY,
        ClauseType.TERMINATION,
        ClauseType.LIABILITY,
        ClauseType.PAYMENT,
        ClauseType.DATA_PROTECTION,
        ClauseType.GOVERNING_LAW,
    )

    override fun detectMissingClauses(
        contractText: String,
        detectedClauses: List<ClauseAnalysis>,
    ): List<MissingClause> {
        val detectedTypes = detectedClauses.map { it.type }.toSet()
        return requiredClauses
            .filterNot { detectedTypes.contains(it) }
            .map { missingType ->
                MissingClause(
                    type = missingType,
                    reason = "No reliable evidence for required clause ${missingType.name.lowercase()}.",
                    severity = if (missingType == ClauseType.LIABILITY) RiskLevel.CRITICAL else RiskLevel.HIGH,
                )
            }
    }
}

class BaselineRuleEngine : RuleEngine {
    override fun evaluateRules(
        contractText: String,
        detectedClauses: List<ClauseAnalysis>,
        rules: List<CustomRule>,
    ): List<RuleAlert> {
        val normalizedText = contractText.lowercase()
        val detectedTypes = detectedClauses.map { it.type }.toSet()

        return rules.mapNotNull { rule ->
            val missingRequiredClause = rule.requiredClause != null && !detectedTypes.contains(rule.requiredClause)
            val matchedKeyword = rule.keyword?.let { normalizedText.contains(it.lowercase()) } ?: false

            if (missingRequiredClause || matchedKeyword) {
                RuleAlert(
                    ruleId = rule.id,
                    title = rule.name,
                    description = rule.description,
                    severity = rule.severity,
                )
            } else {
                null
            }
        }
    }
}

class WeightedRiskScorer : RiskScorer {
    override fun score(
        contractText: String,
        detectedClauses: List<ClauseAnalysis>,
        missingClauses: List<MissingClause>,
        ruleAlerts: List<RuleAlert>,
    ): RiskScore {
        val clauseRiskPoints = detectedClauses.sumOf {
            when (it.riskLevel) {
                RiskLevel.LOW -> 3
                RiskLevel.MEDIUM -> 7
                RiskLevel.HIGH -> 13
                RiskLevel.CRITICAL -> 20
            }
        }
        val missingPoints = missingClauses.sumOf {
            when (it.severity) {
                RiskLevel.LOW -> 5
                RiskLevel.MEDIUM -> 12
                RiskLevel.HIGH -> 18
                RiskLevel.CRITICAL -> 25
            }
        }
        val rulePoints = ruleAlerts.sumOf {
            when (it.severity) {
                RiskLevel.LOW -> 5
                RiskLevel.MEDIUM -> 10
                RiskLevel.HIGH -> 17
                RiskLevel.CRITICAL -> 28
            }
        }

        val score = (clauseRiskPoints + missingPoints + rulePoints).coerceIn(0, 100)
        val level = when {
            score >= 75 -> RiskLevel.CRITICAL
            score >= 50 -> RiskLevel.HIGH
            score >= 25 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        val rationale = listOf(
            "${detectedClauses.size} clauses detected.",
            "${missingClauses.size} required clauses missing.",
            "${ruleAlerts.size} custom rule alerts triggered.",
        )

        return RiskScore(
            overallScore = score,
            riskLevel = level,
            rationale = rationale,
        )
    }
}

class BaselineSuggestionGenerator : SuggestionGenerator {
    override fun generate(
        contractText: String,
        riskScore: RiskScore,
        missingClauses: List<MissingClause>,
        ruleAlerts: List<RuleAlert>,
    ): List<AiSuggestion> {
        val missingClauseSuggestions = missingClauses.take(3).map {
            AiSuggestion(
                title = "Add ${it.type.name.replace('_', ' ').lowercase()} clause",
                description = "Draft and negotiate this clause to reduce ${it.severity.name.lowercase()} exposure.",
                priority = it.severity,
            )
        }

        val ruleSuggestions = ruleAlerts.take(2).map {
            AiSuggestion(
                title = "Review rule alert: ${it.title}",
                description = "${it.description} Validate legal wording with counsel.",
                priority = it.severity,
            )
        }

        val globalSuggestion = AiSuggestion(
            title = "Request human legal review",
            description = "This score is a machine-estimated baseline. Confirm all critical obligations with legal counsel.",
            priority = riskScore.riskLevel,
        )

        return missingClauseSuggestions + ruleSuggestions + globalSuggestion
    }
}


