package licenta.mihai.aicontractriskanalyser.feature.common.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.domain.model.AnalysisStatus
import licenta.mihai.aicontractriskanalyser.domain.model.RiskLevel

object AppSpacing {
    val screen: Dp = 20.dp
    val section: Dp = 18.dp
    val item: Dp = 12.dp
}

enum class PillTone { Brand, Neutral, Success, Warning, Danger }

private val RiskLowColor = Color(0xFF198C73)
private val RiskMediumColor = Color(0xFFB45309)
private val RiskHighColor = Color(0xFFB91C1C)
private val RiskCriticalColor = Color(0xFF7F1D1D)

private val RiskLowSoft = Color(0xFFDDEEE7)
private val RiskMediumSoft = Color(0xFFFAEAD0)
private val RiskHighSoft = Color(0xFFF8D7D6)

fun riskColor(level: RiskLevel): Color = when (level) {
    RiskLevel.LOW -> RiskLowColor
    RiskLevel.MEDIUM -> RiskMediumColor
    RiskLevel.HIGH -> RiskHighColor
    RiskLevel.CRITICAL -> RiskCriticalColor
}

fun riskTone(level: RiskLevel): PillTone = when (level) {
    RiskLevel.LOW -> PillTone.Success
    RiskLevel.MEDIUM -> PillTone.Warning
    RiskLevel.HIGH -> PillTone.Danger
    RiskLevel.CRITICAL -> PillTone.Danger
}

fun statusTone(status: AnalysisStatus): PillTone = when (status) {
    AnalysisStatus.ANALYZED -> PillTone.Success
    AnalysisStatus.FAILED -> PillTone.Danger
    AnalysisStatus.PENDING -> PillTone.Neutral
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = border,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            content()
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    tone: PillTone = PillTone.Brand,
) {
    val containerColor: Color
    val contentColor: Color
    when (tone) {
        PillTone.Brand -> {
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        }
        PillTone.Neutral -> {
            containerColor = MaterialTheme.colorScheme.surfaceVariant
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        }
        PillTone.Success -> {
            containerColor = RiskLowSoft
            contentColor = RiskLowColor
        }
        PillTone.Warning -> {
            containerColor = RiskMediumSoft
            contentColor = RiskMediumColor
        }
        PillTone.Danger -> {
            containerColor = RiskHighSoft
            contentColor = RiskHighColor
        }
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
        )
    }
}

@Composable
fun RiskDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(color = color, shape = CircleShape),
    )
}

@Composable
fun InlineError(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                shape = RoundedCornerShape(16.dp),
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}
