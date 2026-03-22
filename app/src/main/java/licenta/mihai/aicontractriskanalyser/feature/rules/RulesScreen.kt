package licenta.mihai.aicontractriskanalyser.feature.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill

@Composable
fun RulesScreen(
    viewModel: RulesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    var ruleName by remember { mutableStateOf("") }
    var keyword by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.padding(AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.item),
    ) {
        item {
            ScreenHeader(
                title = "Custom Rules",
                subtitle = "Enable policy checks and add keyword-based risk triggers.",
            )
        }

        item {
            SectionCard {
                Text("Add keyword rule", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = ruleName,
                    onValueChange = { ruleName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Rule name") },
                )
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Keyword") },
                )
                Button(
                    onClick = {
                        if (ruleName.isNotBlank() && keyword.isNotBlank()) {
                            viewModel.addKeywordRule(ruleName.trim(), keyword.trim())
                            ruleName = ""
                            keyword = ""
                        }
                    },
                ) {
                    Text("Add rule")
                }
            }
        }

        items(uiState.rules, key = { it.id }) { rule ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(rule.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            rule.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StatusPill(if (rule.enabled) "Enabled" else "Disabled")
                    }
                    Switch(
                        checked = rule.enabled,
                        onCheckedChange = { isEnabled ->
                            viewModel.toggleRule(rule.id, isEnabled)
                        }
                    )
                }
            }
        }
    }
}

