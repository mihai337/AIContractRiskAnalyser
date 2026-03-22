package licenta.mihai.aicontractriskanalyser.feature.contracts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus

@Composable
fun ContractsScreen(
    viewModel: ContractsViewModel,
    onContractClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.contracts.isEmpty()) {
        Column(modifier = modifier.padding(16.dp)) {
            Text("No contracts yet", style = MaterialTheme.typography.headlineSmall)
            Text("Upload a PDF to generate the first analysis.")
        }
        return
    }

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(uiState.contracts, key = { it.id }) { contract ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onContractClick(contract.id) }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(contract.fileName, style = MaterialTheme.typography.titleMedium)
                    Text("Status: ${contract.status.name}", style = MaterialTheme.typography.bodySmall)
                    if (contract.status == AnalysisStatus.ANALYZED) {
                        val score = contract.analysisResult?.riskScore?.overallScore ?: 0
                        Text("Risk score: $score/100", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

