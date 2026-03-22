package licenta.mihai.aicontractriskanalyser.feature.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ContractDetailsScreen(
    viewModel: ContractDetailsViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val contract = uiState.contract

    if (contract == null) {
        Column(modifier = modifier.padding(16.dp)) {
            Text("Contract not found", style = MaterialTheme.typography.headlineSmall)
        }
        return
    }

    val analysis = contract.analysisResult
    if (analysis == null) {
        Column(modifier = modifier.padding(16.dp)) {
            Text(contract.fileName, style = MaterialTheme.typography.headlineSmall)
            Text("Analysis is not available.")
        }
        return
    }

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(contract.fileName, style = MaterialTheme.typography.headlineSmall)
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Overall risk: ${analysis.riskScore.overallScore}/100")
                    LinearProgressIndicator(
                        progress = { analysis.riskScore.overallScore / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("Risk level: ${analysis.riskScore.riskLevel.name}")
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Detected clauses", style = MaterialTheme.typography.titleMedium)
                    Text("${analysis.detectedClauses.size} clauses classified")
                }
            }
        }
        items(analysis.detectedClauses, key = { it.id }) { clause ->
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(clause.title, style = MaterialTheme.typography.titleSmall)
                    Text("Type: ${clause.type.name}")
                    Text("Risk: ${clause.riskLevel.name}")
                    Text(clause.snippet, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Missing clauses", style = MaterialTheme.typography.titleMedium)
                    if (analysis.missingClauses.isEmpty()) {
                        Text("No missing mandatory clauses detected.")
                    } else {
                        analysis.missingClauses.forEach { missing ->
                            Text("- ${missing.type.name}: ${missing.reason}")
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("AI Suggestions", style = MaterialTheme.typography.titleMedium)
                    analysis.aiSuggestions.take(5).forEach { suggestion ->
                        Text("- ${suggestion.title}: ${suggestion.description}")
                    }
                }
            }
        }
    }
}

