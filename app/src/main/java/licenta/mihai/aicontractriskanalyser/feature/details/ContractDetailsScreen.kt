package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.InlineError
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill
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

                TextButton(
                    onClick = { viewModel.deleteContract() },
                    enabled = !uiState.isDeleting && !uiState.isAnalyzing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (uiState.isDeleting) "Deleting..." else "Delete contract")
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
                Text("Overall risk", style = MaterialTheme.typography.titleMedium)
                Text("${analysis.riskScore.overallScore}/100", style = MaterialTheme.typography.headlineMedium)
                LinearProgressIndicator(
                    progress = { analysis.riskScore.overallScore / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
                StatusPill("${analysis.riskScore.riskLevel.name} RISK")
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(clause.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill("${clause.type.name} | ${clause.riskLevel.name}")
                    }

                    Text(
                        "\"${clause.snippet.trim()}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (insight != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Summary",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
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
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                insight.recommendation,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        if (insight.issues.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Issues",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                                insight.issues.forEach { issue ->
                                    Text(
                                        "• ${issue.issueType} (${issue.severity.name}): ${issue.explanation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (insight.evidence.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Evidence",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                insight.evidence.take(2).forEach { evidence ->
                                    Text(
                                        "• ${evidence.clauseType}: ${evidence.snippet.take(120).trim()}...",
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
        item {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Missing clauses", style = MaterialTheme.typography.titleMedium)
                    if (analysis.missingClauses.isEmpty()) {
                        Text("No missing mandatory clauses detected.")
                    } else {
                        analysis.missingClauses.forEach { missing ->
                            Text(
                                "${missing.type.name}: ${missing.reason}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("AI Suggestions", style = MaterialTheme.typography.titleMedium)
                    analysis.aiSuggestions.take(5).forEach { suggestion ->
                        Text(
                            "${suggestion.title}: ${suggestion.description}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
