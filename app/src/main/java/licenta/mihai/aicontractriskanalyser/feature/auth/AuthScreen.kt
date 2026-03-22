package licenta.mihai.aicontractriskanalyser.feature.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import licenta.mihai.aicontractriskanalyser.R
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.InlineError
import licenta.mihai.aicontractriskanalyser.ui.theme.Neutral95
import licenta.mihai.aicontractriskanalyser.ui.theme.Peach
import licenta.mihai.aicontractriskanalyser.ui.theme.RoyalBlue
import licenta.mihai.aicontractriskanalyser.ui.theme.SkyBlue
import licenta.mihai.aicontractriskanalyser.ui.theme.Tangerine

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val webClientId = context.getString(R.string.default_web_client_id)

    val googleSignInClient = GoogleSignIn.getClient(
        context,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(webClientId)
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
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = AppSpacing.screen)
            .padding(top = 16.dp, bottom = AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.section),
    ) {
        AuthHeroArtwork()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Sign in with Google",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Use your Google account to access your contract dashboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { googleSignInLauncher.launch(googleSignInClient.signInIntent) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Text("Continue with Google")
            }
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 6.dp))
                }
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                InlineError(uiState.errorMessage.orEmpty())
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AuthHeroArtwork() {
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Neutral95),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val leftBlob = Path().apply {
                moveTo(0f, 0f)
                lineTo(width * 0.58f, 0f)
                cubicTo(
                    width * 0.52f,
                    height * 0.11f,
                    width * 0.28f,
                    height * 0.33f,
                    0f,
                    height * 0.35f,
                )
                close()
            }
            drawPath(leftBlob, color = RoyalBlue)

            val rightBlob = Path().apply {
                moveTo(width * 0.42f, 0f)
                lineTo(width, 0f)
                lineTo(width, height * 0.61f)
                cubicTo(
                    width * 0.81f,
                    height * 0.57f,
                    width * 0.67f,
                    height * 0.33f,
                    width * 0.52f,
                    height * 0.16f,
                )
                close()
            }
            drawPath(rightBlob, color = Tangerine)

            drawCircle(
                color = Peach,
                radius = width * 0.15f,
                center = Offset(width * 0.50f, height * 0.50f),
            )

            val waveStartY = height * 0.40f
            val linePath = Path().apply {
                moveTo(width * 0.08f, waveStartY)
                cubicTo(
                    width * 0.40f,
                    waveStartY + 28f,
                    width * 0.75f,
                    waveStartY - 24f,
                    width,
                    waveStartY + 42f,
                )
            }
            drawPath(
                path = linePath,
                color = lerp(SkyBlue, surfaceColor, 0.4f),
                style = Stroke(width = 3.4f),
            )
            drawPath(
                path = linePath,
                color = surfaceColor,
                style = Stroke(width = 1.2f),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 22.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Welcome",
                style = MaterialTheme.typography.headlineMedium,
                color = Tangerine,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Back",
                style = MaterialTheme.typography.headlineMedium,
                color = Tangerine,
                fontWeight = FontWeight.Bold,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            Text(
                text = "Secure Google Login",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

