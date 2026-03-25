package com.example.ledgerapp.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.ui.screen.settings.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "设置", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = uiState.monthTitle, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = uiState.budgetAmountInput,
                    onValueChange = viewModel::onBudgetAmountChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("本月预算") },
                    placeholder = { Text("例如 3000") },
                )

                Text(text = "提醒阈值", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.thresholdOptions, key = { it }) { option ->
                        FilterChip(
                            selected = uiState.warningThresholdPercent == option,
                            onClick = { viewModel.onWarningThresholdChanged(option) },
                            label = { Text("$option%") },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "预算提醒", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "达到阈值后在首页显示提醒信息",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Switch(
                        checked = uiState.budgetReminderEnabled,
                        onCheckedChange = viewModel::onBudgetReminderChanged,
                    )
                }

                Button(
                    onClick = viewModel::saveBudget,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSaving,
                ) {
                    Text(if (uiState.isSaving) "保存中..." else "保存预算")
                }

                uiState.message?.let { message ->
                    TextButton(onClick = viewModel::dismissMessage) {
                        Text(message)
                    }
                }
            }
        }
    }
}
