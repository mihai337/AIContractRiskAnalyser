package licenta.mihai.aicontractriskanalyser.feature.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.dp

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
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Upload contract PDF",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Pick a contract file, run automated analysis, and review risk hotspots.",
            style = MaterialTheme.typography.bodyMedium,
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
            Text("Analyzing contract...")
        }
        if (!uiState.errorMessage.isNullOrBlank()) {
            Text(
                text = "Analysis failed: ${uiState.errorMessage}",
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}


