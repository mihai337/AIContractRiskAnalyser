package licenta.mihai.aicontractriskanalyser.feature.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.InlineError
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard

@Composable
fun UploadScreen(
    viewModel: UploadViewModel,
    onContractAnalyzed: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = uri.lastPathSegment ?: "contract.pdf"
            viewModel.analyzeContract(fileName = fileName, sourceUri = uri.toString())
        }
    }

    LaunchedEffect(uiState.lastAnalyzedContractId) {
        val contractId = uiState.lastAnalyzedContractId ?: return@LaunchedEffect
        onContractAnalyzed(contractId)
        viewModel.consumeNavigationSignal()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.section),
    ) {
        ScreenHeader(
            title = "Upload Contract",
            subtitle = "Select a PDF and generate clause-level risk analysis in one step.",
        )

        SectionCard {
            Text(
                text = "Ready for analysis",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Your uploaded contracts are processed securely and then added to your dashboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { pdfPickerLauncher.launch("application/pdf") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isAnalyzing,
            ) {
                Text("Select PDF")
            }
            if (uiState.isAnalyzing) {
                CircularProgressIndicator()
                Text("Analyzing contract...", style = MaterialTheme.typography.bodyMedium)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                InlineError("Analysis failed: ${uiState.errorMessage}")
            }
        }
    }
}


