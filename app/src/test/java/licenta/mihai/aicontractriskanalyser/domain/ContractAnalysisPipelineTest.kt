package licenta.mihai.aicontractriskanalyser.domain

import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineMissingClauseDetector
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineRuleEngine
import licenta.mihai.aicontractriskanalyser.data.analysis.KeywordClauseDetector
import licenta.mihai.aicontractriskanalyser.data.analysis.WeightedRiskScorer
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import org.junit.Assert.assertTrue
import org.junit.Test

class ContractAnalysisPipelineTest {

    @Test
    fun `pipeline returns elevated risk when key clauses are missing and rules trigger`() {
        val text = """
            This contract includes confidentiality and payment obligations.
            Supplier accepts unlimited liability for all direct and indirect damages.
        """.trimIndent()

        val detector = KeywordClauseDetector()
        val missingDetector = BaselineMissingClauseDetector()
        val ruleEngine = BaselineRuleEngine()
        val scorer = WeightedRiskScorer()

        val detected = detector.detectClauses(text)
        val missing = missingDetector.detectMissingClauses(text, detected)
        val alerts = ruleEngine.evaluateRules(
            contractText = text,
            detectedClauses = detected,
            rules = listOf(
                CustomRule(
                    name = "Termination is mandatory",
                    description = "Termination clause must exist.",
                    requiredClause = ClauseType.TERMINATION,
                    severity = RiskLevel.HIGH,
                ),
                CustomRule(
                    name = "Unlimited liability flag",
                    description = "Unlimited liability must be negotiated.",
                    keyword = "unlimited liability",
                    severity = RiskLevel.CRITICAL,
                ),
            )
        )

        val score = scorer.score(text, detected, missing, alerts)

        assertTrue("Expected missing clauses to be detected", missing.isNotEmpty())
        assertTrue("Expected at least one custom rule alert", alerts.isNotEmpty())
        assertTrue("Expected overall score to be medium or higher", score.overallScore >= 25)
    }
}

