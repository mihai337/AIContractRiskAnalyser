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
    onContractUploaded: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = uri.lastPathSegment ?: "contract.pdf"
            viewModel.uploadContract(fileName = fileName, sourceUri = uri.toString())
        }
    }

    LaunchedEffect(uiState.lastUploadedContractId) {
        val contractId = uiState.lastUploadedContractId ?: return@LaunchedEffect
        onContractUploaded(contractId)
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
            subtitle = "Upload a PDF to your contract library, then analyze it from details.",
        )

        SectionCard {
            Text(
                text = "Ready to upload",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Once uploaded, open the contract details page to apply custom rules and run analysis.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { pdfPickerLauncher.launch("application/pdf") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isUploading,
            ) {
                Text("Select PDF")
            }
            if (uiState.isUploading) {
                CircularProgressIndicator()
                Text("Uploading contract...", style = MaterialTheme.typography.bodyMedium)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                InlineError("Upload failed: ${uiState.errorMessage}")
            }
        }
    }
}


