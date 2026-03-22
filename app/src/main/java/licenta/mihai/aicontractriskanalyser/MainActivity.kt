package licenta.mihai.aicontractriskanalyser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import licenta.mihai.aicontractriskanalyser.core.AppContainer
import licenta.mihai.aicontractriskanalyser.feature.navigation.ContractRiskAnalyzerApp
import licenta.mihai.aicontractriskanalyser.ui.theme.AIContractRiskAnalyserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIContractRiskAnalyserTheme {
                val appContainer = remember { AppContainer.from(applicationContext) }
                ContractRiskAnalyzerApp(
                    appContainer = appContainer,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
fun AppPreview(modifier: Modifier = Modifier) {
    // Preview intentionally keeps static content because AppContainer requires Android runtime objects.
    AIContractRiskAnalyserTheme {
        androidx.compose.material3.Text(
            text = "AI Contract Risk Analyzer",
            modifier = modifier,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreviewWrapper() {
    AppPreview()
}