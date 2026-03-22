package licenta.mihai.aicontractriskanalyser.feature.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import licenta.mihai.aicontractriskanalyser.BuildConfig
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.InlineError
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    val googleSignInClient = GoogleSignIn.getClient(
        context,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(BuildConfig.FIREBASE_WEB_CLIENT_ID)
            .build(),
    )

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { activityResult ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(activityResult.data)
        runCatching { task.getResult(ApiException::class.java) }
            .onSuccess { account ->
                val idToken = account.idToken
                if (!idToken.isNullOrBlank()) {
                    viewModel.signInWithGoogleIdToken(idToken)
                } else {
                    viewModel.onAuthError(IllegalStateException("Google sign-in did not return an ID token."))
                }
            }
            .onFailure { error ->
                viewModel.onAuthError(error)
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.section),
    ) {
        ScreenHeader(
            title = "Contract Risk Analyzer",
            subtitle = "Sign in with Google to sync contracts and run secure risk analysis.",
        )

        SectionCard {
            Text(
                text = "Welcome",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "One account gives you cloud-backed contract uploads, analysis history, and custom rule management.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { googleSignInLauncher.launch(googleSignInClient.signInIntent) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
            ) {
                Text("Continue with Google")
            }
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 4.dp))
                }
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                InlineError(uiState.errorMessage.orEmpty())
            }
        }
    }
}

