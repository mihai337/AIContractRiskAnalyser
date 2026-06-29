package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.InlineError
import licenta.mihai.aicontractriskanalyser.feature.common.ui.PillTone
import licenta.mihai.aicontractriskanalyser.feature.common.ui.RiskDot
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill
import licenta.mihai.aicontractriskanalyser.feature.common.ui.riskColor
import licenta.mihai.aicontractriskanalyser.feature.common.ui.riskTone
import androidx.compose.runtime.LaunchedEffect

@Composable
fun ContractDetailsScreen(
    viewModel: ContractDetailsViewModel,
    modifier: Modifier = Modifier,
    onNavigateToContracts: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val contract = uiState.contract

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is ContractDetailsEvent.NavigateBack) {
                onNavigateToContracts()
            }
        }
    }

    if (contract == null) {
        Column(modifier = modifier.padding(AppSpacing.screen)) {
            ScreenHeader("Contract not found", "The selected contract is unavailable.")
        }
        return
    }

    val analysis = contract.analysisResult
    val displayName = contract.fileName.ifBlank { "Untitled contract" }

    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.padding(AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.item),
    ) {
        item {
            ScreenHeader(
                title = displayName,
                subtitle = "Apply rules and run analysis from backend.",
            )
        }

        item {
            SectionCard {
                Text("Apply custom rules", style = MaterialTheme.typography.titleMedium)
                if (uiState.availableRules.isEmpty()) {
                    Text(
                        "No rules available. Add rules from the Rules tab.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    uiState.availableRules.forEach { rule ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    rule.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Checkbox(
                                checked = uiState.selectedRuleIds.contains(rule.id),
                                onCheckedChange = { selected ->
                                    viewModel.toggleRuleSelection(rule.id, selected)
                                },
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.analyzeContract() },
                    enabled = !uiState.isAnalyzing && !uiState.isDeleting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (uiState.isAnalyzing) "Analyzing..." else "Analyze")
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    InlineError(uiState.errorMessage.orEmpty())
                }
            }
        }

        if (analysis != null && !analysis.isContract) {
            item {
                SectionCard {
                    Text("Not a contract", style = MaterialTheme.typography.titleMedium)
                    Text(
                        analysis.nonContractReason ?: "This document does not appear to be a contract.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                DangerZoneCard(
                    isDeleting = uiState.isDeleting,
                    isAnalyzing = uiState.isAnalyzing,
                    onDeleteClick = { confirmDelete = true },
                )
            }
            return@LazyColumn
        }

        if (analysis == null) {
            item {
                SectionCard {
                    Text("No analysis yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Run analysis to view risk score, clause detection, and suggestions.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                DangerZoneCard(
                    isDeleting = uiState.isDeleting,
                    isAnalyzing = uiState.isAnalyzing,
                    onDeleteClick = { confirmDelete = true },
                )
            }
            return@LazyColumn
        }

        item {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Contract type", style = MaterialTheme.typography.titleMedium)
                    Text(
                        analysis.contractType.replace('_', ' ').ifBlank { "Unknown" },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Confidence: ${(analysis.contractTypeConfidence * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Overall risk", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        text = "${analysis.riskScore.riskLevel.name} RISK",
                        tone = riskTone(analysis.riskScore.riskLevel),
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        "${analysis.riskScore.overallScore}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = riskColor(analysis.riskScore.riskLevel),
                    )
                    Text(
                        "/100",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                RiskMeter(
                    score = analysis.riskScore.overallScore,
                    level = analysis.riskScore.riskLevel,
                )
            }
        }
        item {
            SectionCard {
                Text("Detected clauses", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${analysis.detectedClauses.size} clauses classified",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(analysis.detectedClauses, key = { it.id }) { clause ->
            val insight = analysis.clauseInsights.firstOrNull { it.clauseId == clause.id }
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            clause.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(text = clause.type.name, tone = PillTone.Neutral)
                            StatusPill(text = clause.riskLevel.name, tone = riskTone(clause.riskLevel))
                        }
                    }

                    if (insight != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Summary",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                insight.summary,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Recommendation",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                insight.recommendation,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        if (insight.issues.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Issues",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                insight.issues.forEach { issue ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        RiskDot(
                                            color = riskColor(issue.severity),
                                            modifier = Modifier.padding(top = 5.dp),
                                        )
                                        Text(
                                            "${issue.issueType} (${issue.severity.name}): ${issue.explanation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Missing clauses", style = MaterialTheme.typography.titleMedium)
                    if (analysis.missingClauses.isEmpty()) {
                        Text(
                            "No missing mandatory clauses detected.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        analysis.missingClauses.forEach { missing ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                RiskDot(
                                    color = riskColor(missing.severity),
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                                Text(
                                    "${missing.type.name}: ${missing.reason}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            DangerZoneCard(
                isDeleting = uiState.isDeleting,
                isAnalyzing = uiState.isAnalyzing,
                onDeleteClick = { confirmDelete = true },
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete contract?") },
            text = { Text("This will permanently remove the contract and its analysis.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        viewModel.deleteContract()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun DangerZoneCard(
    isDeleting: Boolean,
    isAnalyzing: Boolean,
    onDeleteClick: () -> Unit,
) {
    SectionCard(
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
    ) {
        TextButton(
            onClick = onDeleteClick,
            enabled = !isDeleting && !isAnalyzing,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(26.dp),
            )
            Text(
                text = if (isDeleting) "Deleting..." else "Delete contract",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun RiskMeter(score: Int, level: RiskLevel) {
    val clamped = score.coerceIn(0, 100)
    val accent = riskColor(level)
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(50))
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped / 100f)
                .clip(RoundedCornerShape(50))
                .background(accent),
        )
    }
}
