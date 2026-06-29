package licenta.mihai.aicontractriskanalyser.feature.contracts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill
import licenta.mihai.aicontractriskanalyser.feature.common.ui.riskColor
import licenta.mihai.aicontractriskanalyser.feature.common.ui.statusTone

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
            ContractsEmptyState(
                errorMessage = uiState.errorMessage,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppSpacing.screen),
            )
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
                    ContractRow(
                        displayName = contract.fileName.ifBlank { "Untitled contract" },
                        status = contract.status,
                        scoreText = contract.analysisResult
                            ?.takeIf { contract.status == AnalysisStatus.ANALYZED }
                            ?.let { "Risk score: ${it.riskScore.overallScore}/100" },
                        scoreColor = contract.analysisResult
                            ?.takeIf { contract.status == AnalysisStatus.ANALYZED }
                            ?.let { riskColor(it.riskScore.riskLevel) },
                        onClick = { onContractClick(contract.id) },
                    )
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
private fun ContractsEmptyState(
    errorMessage: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(28.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(46.dp),
            )
        }
        Text(
            text = "Contracts",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 20.dp),
        )
        Text(
            text = "No contracts yet. Upload your first PDF to populate this dashboard.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, start = 16.dp, end = 16.dp),
        )
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun ContractRow(
    displayName: String,
    status: AnalysisStatus,
    scoreText: String?,
    scoreColor: androidx.compose.ui.graphics.Color?,
    onClick: () -> Unit,
) {
    SectionCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                StatusPill(
                    text = "Status: ${status.name}",
                    tone = statusTone(status),
                )
                if (scoreText != null) {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scoreColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
