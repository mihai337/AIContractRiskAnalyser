package licenta.mihai.aicontractriskanalyser.data.remote

import licenta.mihai.aicontractriskanalyser.domain.model.AiSuggestion
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseAnalysis
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseInsight
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseIssue
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.domain.model.ContractAnalysisResult
import licenta.mihai.aicontractriskanalyser.domain.model.ContractRecord
import licenta.mihai.aicontractriskanalyser.domain.model.CustomRule
import licenta.mihai.aicontractriskanalyser.domain.model.MissingClause
import licenta.mihai.aicontractriskanalyser.domain.model.RetrievalEvidence
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import licenta.mihai.aicontractriskanalyser.domain.model.RiskScore
import licenta.mihai.aicontractriskanalyser.domain.model.RuleAlert
import java.time.Instant

internal fun ContractRecord.toDto(): ContractRecordDto {
    return ContractRecordDto(
        id = id,
        fileName = fileName,
        sourceUri = sourceUri,
        uploadedAtEpochSeconds = uploadedAt.epochSecond,
        status = status.name,
        analysis = analysisResult?.toDto(),
        selectedRuleIds = selectedRuleIds,
    )
}

internal fun ContractAnalysisResult.toDto(): ContractAnalysisDto {
    return ContractAnalysisDto(
        detectedClauses = detectedClauses.map { it.toDto() },
        missingClauses = missingClauses.map { it.toDto() },
        riskScore = riskScore.toDto(),
        aiSuggestions = aiSuggestions.map { it.toDto() },
        ruleAlerts = ruleAlerts.map { it.toDto() },
        clauseInsights = clauseInsights.map { it.toDto() },
        generatedAtEpochSeconds = generatedAt.epochSecond,
        contractType = contractType,
        contractTypeConfidence = contractTypeConfidence,
        isContract = isContract,
        nonContractReason = nonContractReason,
    )
}

internal fun ClauseAnalysis.toDto(): ClauseAnalysisDto {
    return ClauseAnalysisDto(
        id = id,
        type = type.name,
        title = title,
        snippet = snippet,
        confidence = confidence,
        riskLevel = riskLevel.name,
    )
}

internal fun MissingClause.toDto(): MissingClauseDto {
    return MissingClauseDto(type = type.name, reason = reason, severity = severity.name)
}

internal fun RiskScore.toDto(): RiskScoreDto {
    return RiskScoreDto(overallScore = overallScore, riskLevel = riskLevel.name, rationale = rationale)
}

internal fun AiSuggestion.toDto(): AiSuggestionDto {
    return AiSuggestionDto(id = id, title = title, description = description, priority = priority.name)
}

internal fun RuleAlert.toDto(): RuleAlertDto {
    return RuleAlertDto(ruleId = ruleId, title = title, description = description, severity = severity.name)
}

internal fun ClauseInsight.toDto(): ClauseInsightDto {
    return ClauseInsightDto(
        clauseId = clauseId,
        riskLevel = riskLevel.name,
        riskScore = riskScore,
        confidence = confidence,
        summary = summary,
        recommendation = recommendation,
        issues = issues.map { it.toDto() },
        evidence = evidence.map { it.toDto() },
    )
}

internal fun ClauseIssue.toDto(): ClauseIssueDto {
    return ClauseIssueDto(
        issueType = issueType,
        severity = severity.name,
        explanation = explanation,
        highlightedText = highlightedText,
    )
}

internal fun RetrievalEvidence.toDto(): RetrievalEvidenceDto {
    return RetrievalEvidenceDto(
        clauseId = clauseId,
        contractId = contractId,
        clauseType = clauseType,
        snippet = snippet,
        distance = distance,
    )
}

internal fun ContractRecordDto.toDomain(): ContractRecord {
    return ContractRecord(
        id = id,
        fileName = fileName,
        sourceUri = sourceUri,
        uploadedAt = Instant.ofEpochSecond(uploadedAtEpochSeconds),
        status = enumValueOrDefault(status, AnalysisStatus.PENDING),
        analysisResult = analysis?.toDomain(),
        selectedRuleIds = selectedRuleIds,
    )
}

internal fun ContractAnalysisDto.toDomain(): ContractAnalysisResult {
    return ContractAnalysisResult(
        detectedClauses = detectedClauses.map { it.toDomain() },
        missingClauses = missingClauses.map { it.toDomain() },
        riskScore = riskScore.toDomain(),
        aiSuggestions = aiSuggestions.map { it.toDomain() },
        ruleAlerts = ruleAlerts.map { it.toDomain() },
        clauseInsights = clauseInsights.map { it.toDomain() },
        generatedAt = Instant.ofEpochSecond(generatedAtEpochSeconds),
        contractType = contractType ?: "UNKNOWN",
        contractTypeConfidence = contractTypeConfidence ?: 0.0,
        isContract = isContract ?: true,
        nonContractReason = nonContractReason,
    )
}

internal fun ClauseAnalysisDto.toDomain(): ClauseAnalysis {
    return ClauseAnalysis(
        id = id,
        type = enumValueOrDefault(type, ClauseType.OTHER),
        title = title,
        snippet = snippet,
        confidence = confidence,
        riskLevel = enumValueOrDefault(riskLevel, RiskLevel.MEDIUM),
    )
}

internal fun MissingClauseDto.toDomain(): MissingClause {
    return MissingClause(
        type = enumValueOrDefault(type, ClauseType.OTHER),
        reason = reason,
        severity = enumValueOrDefault(severity, RiskLevel.MEDIUM),
    )
}

internal fun RiskScoreDto.toDomain(): RiskScore {
    return RiskScore(
        overallScore = overallScore,
        riskLevel = enumValueOrDefault(riskLevel, RiskLevel.MEDIUM),
        rationale = rationale,
    )
}

internal fun AiSuggestionDto.toDomain(): AiSuggestion {
    return AiSuggestion(
        id = id,
        title = title,
        description = description,
        priority = enumValueOrDefault(priority, RiskLevel.MEDIUM),
    )
}

internal fun RuleAlertDto.toDomain(): RuleAlert {
    return RuleAlert(
        ruleId = ruleId,
        title = title,
        description = description,
        severity = enumValueOrDefault(severity, RiskLevel.MEDIUM),
    )
}

internal fun ClauseInsightDto.toDomain(): ClauseInsight {
    return ClauseInsight(
        clauseId = clauseId,
        riskLevel = enumValueOrDefault(riskLevel, RiskLevel.MEDIUM),
        riskScore = riskScore,
        confidence = confidence,
        summary = summary,
        recommendation = recommendation,
        issues = issues.map { it.toDomain() },
        evidence = evidence.map { it.toDomain() },
    )
}

internal fun ClauseIssueDto.toDomain(): ClauseIssue {
    return ClauseIssue(
        issueType = issueType,
        severity = enumValueOrDefault(severity, RiskLevel.MEDIUM),
        explanation = explanation,
        highlightedText = highlightedText,
    )
}

internal fun RetrievalEvidenceDto.toDomain(): RetrievalEvidence {
    return RetrievalEvidence(
        clauseId = clauseId,
        contractId = contractId,
        clauseType = clauseType,
        snippet = snippet,
        distance = distance,
    )
}

internal fun CustomRule.toDto(): CustomRuleDto {
    return CustomRuleDto(
        id = id,
        name = name,
        description = description,
        requiredClause = requiredClause?.name,
        keyword = keyword,
        severity = severity.name,
        enabled = enabled,
    )
}

internal fun CustomRuleDto.toDomain(): CustomRule {
    return CustomRule(
        id = id,
        name = name,
        description = description,
        requiredClause = requiredClause?.let { enumValueOrDefault(it, ClauseType.OTHER) },
        keyword = keyword,
        severity = enumValueOrDefault(severity, RiskLevel.MEDIUM),
        enabled = enabled,
    )
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, default: T): T {
    return enumValues<T>().firstOrNull { it.name == value } ?: default
}
