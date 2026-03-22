package licenta.mihai.aicontractriskanalyser.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Tangerine,
    onPrimary = Neutral10,
    primaryContainer = TangerineDark,
    onPrimaryContainer = Neutral100,
    secondary = SkyBlue,
    onSecondary = Neutral10,
    background = Neutral10,
    onBackground = Neutral95,
    surface = Neutral30,
    onSurface = Neutral95,
    surfaceVariant = RoyalBlueDark,
    onSurfaceVariant = SkyBlue,
    outline = Neutral60,
    error = ErrorRed,
)

private val LightColorScheme = lightColorScheme(
    primary = Tangerine,
    onPrimary = Neutral100,
    primaryContainer = Peach,
    onPrimaryContainer = TangerineDark,
    secondary = RoyalBlue,
    onSecondary = Neutral100,
    background = Neutral98,
    onBackground = Neutral10,
    surface = Neutral100,
    onSurface = Neutral10,
    surfaceVariant = Neutral95,
    onSurfaceVariant = Neutral30,
    outline = Neutral90,
    error = ErrorRed,
)

@Composable
fun AIContractRiskAnalyserTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}