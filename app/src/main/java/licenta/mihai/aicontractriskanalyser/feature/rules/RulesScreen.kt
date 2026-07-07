package licenta.mihai.aicontractriskanalyser.feature.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import licenta.mihai.aicontractriskanalyser.domain.model.ClauseType
import licenta.mihai.aicontractriskanalyser.feature.common.ui.AppSpacing
import licenta.mihai.aicontractriskanalyser.feature.common.ui.PillTone
import licenta.mihai.aicontractriskanalyser.feature.common.ui.ScreenHeader
import licenta.mihai.aicontractriskanalyser.feature.common.ui.SectionCard
import licenta.mihai.aicontractriskanalyser.feature.common.ui.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
    viewModel: RulesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    var ruleName by remember { mutableStateOf("") }
    var policy by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<ClauseType?>(null) }
    var typeMenuOpen by remember { mutableStateOf(false) }
    val clauseTypeOptions = remember { ClauseType.entries.filter { it != ClauseType.OTHER } }

    LazyColumn(
        modifier = modifier.padding(AppSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.item),
    ) {
        item {
            ScreenHeader(
                title = "Custom Rules",
                subtitle = "Pick the clauses to check for. A clause that's found is analysed against its policy; a clause that's missing is flagged.",
            )
        }

        item {
            SectionCard {
                Text("Add rule", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = ruleName,
                    onValueChange = { ruleName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Rule name") },
                )
                OutlinedTextField(
                    value = policy,
                    onValueChange = { policy = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Policy") },
                    placeholder = { Text("e.g. Should contain copyrights for product") },
                )
                ExposedDropdownMenuBox(
                    expanded = typeMenuOpen,
                    onExpandedChange = { typeMenuOpen = it },
                ) {
                    OutlinedTextField(
                        value = selectedType?.name?.replace('_', ' ') ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Clause type") },
                        placeholder = { Text("Select a clause type") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuOpen)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = typeMenuOpen,
                        onDismissRequest = { typeMenuOpen = false },
                    ) {
                        clauseTypeOptions.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name.replace('_', ' ')) },
                                onClick = {
                                    selectedType = type
                                    typeMenuOpen = false
                                },
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        val type = selectedType
                        if (ruleName.isNotBlank() && policy.isNotBlank() && type != null) {
                            viewModel.addRule(ruleName.trim(), type, policy.trim())
                            ruleName = ""
                            policy = ""
                            selectedType = null
                        }
                    },
                    enabled = ruleName.isNotBlank() && policy.isNotBlank() && selectedType != null,
                    modifier = Modifier.fillMaxWidth(),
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
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(rule.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            rule.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StatusPill(
                            text = if (rule.enabled) "Enabled" else "Disabled",
                            tone = if (rule.enabled) PillTone.Success else PillTone.Neutral,
                        )
                    }
                    Switch(
                        checked = rule.enabled,
                        onCheckedChange = { isEnabled ->
                            viewModel.toggleRule(rule.id, isEnabled)
                        },
                    )
                }
            }
        }
    }
}
