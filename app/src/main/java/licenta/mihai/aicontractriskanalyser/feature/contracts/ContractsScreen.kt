package licenta.mihai.aicontractriskanalyser.feature.contracts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.ExperimentalMaterialApi
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ContractsScreen(
    viewModel: ContractsViewModel,
    onContractClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val refreshState = rememberPullRefreshState(
        refreshing = uiState.isRefreshing,
        onRefresh = { viewModel.refreshContracts() },
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .pullRefresh(refreshState),
    ) {
        if (uiState.contracts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppSpacing.screen),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.item),
            ) {
                ScreenHeader(
                    title = "Contracts",
                    subtitle = "No contracts yet. Upload your first PDF to populate this dashboard.",
                )
                ContractsErrorMessage(uiState.errorMessage)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppSpacing.screen),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.item),
            ) {
                item {
                    ScreenHeader(
                        title = "Contracts",
                        subtitle = "Browse previous analyses and open details for clause-level insights.",
                    )
                    ContractsErrorMessage(uiState.errorMessage, topPadding = 6.dp)
                }

                items(uiState.contracts, key = { it.id }) { contract ->
                    val displayName = contract.fileName.ifBlank { "Untitled contract" }
                    SectionCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onContractClick(contract.id) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(displayName, style = MaterialTheme.typography.titleMedium)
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

        PullRefreshIndicator(
            refreshing = uiState.isRefreshing,
            state = refreshState,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun ContractsErrorMessage(message: String?, topPadding: Dp = 0.dp) {
    if (message.isNullOrBlank()) {
        return
    }
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = if (topPadding == 0.dp) Modifier else Modifier.padding(top = topPadding),
    )
}
