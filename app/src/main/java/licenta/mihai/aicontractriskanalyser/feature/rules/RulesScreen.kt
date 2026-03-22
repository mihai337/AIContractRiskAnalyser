package licenta.mihai.aicontractriskanalyser.feature.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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

@Composable
fun RulesScreen(
    viewModel: RulesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    var ruleName by remember { mutableStateOf("") }
    var keyword by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Custom Rules", style = MaterialTheme.typography.headlineSmall)
            Text("Enable/disable risk rules and add keyword checks.")
        }

        item {
            Card {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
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
        }

        items(uiState.rules, key = { it.id }) { rule ->
            Card {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(rule.name, style = MaterialTheme.typography.titleMedium)
                        Text(rule.description, style = MaterialTheme.typography.bodySmall)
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

