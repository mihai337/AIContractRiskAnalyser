package licenta.mihai.aicontractriskanalyser.feature.contracts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill

@Composable
fun ContractsScreen(
    viewModel: ContractsViewModel,
    onContractClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.contracts.isEmpty()) {
        Column(modifier = modifier.padding(AppSpacing.screen)) {
            ScreenHeader(
                title = "Contracts",
                subtitle = "No contracts yet. Upload your first PDF to populate this dashboard.",
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.padding(AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.item),
    ) {
        item {
            ScreenHeader(
                title = "Contracts",
                subtitle = "Browse previous analyses and open details for clause-level insights.",
            )
        }

        items(uiState.contracts, key = { it.id }) { contract ->
            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onContractClick(contract.id) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(contract.fileName, style = MaterialTheme.typography.titleMedium)
                    StatusPill("Status: ${contract.status.name}")
                    if (contract.status == AnalysisStatus.ANALYZED) {
                        val score = contract.analysisResult?.riskScore?.overallScore ?: 0
                        Text(
                            "Risk score: $score/100",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

