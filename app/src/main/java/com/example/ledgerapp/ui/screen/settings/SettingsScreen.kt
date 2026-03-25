package com.example.ledgerapp.ui.screen.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.ui.screen.settings.model.ManagedCategoryItem
import com.example.ledgerapp.ui.screen.settings.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = "设置", style = MaterialTheme.typography.headlineSmall)
        }

        item {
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
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = "分类管理", style = MaterialTheme.typography.titleMedium)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = uiState.selectedCategoryType == TransactionType.EXPENSE,
                            onClick = { viewModel.onCategoryTypeSelected(TransactionType.EXPENSE) },
                            label = { Text("支出分类") },
                        )
                        FilterChip(
                            selected = uiState.selectedCategoryType == TransactionType.INCOME,
                            onClick = { viewModel.onCategoryTypeSelected(TransactionType.INCOME) },
                            label = { Text("收入分类") },
                        )
                    }

                    OutlinedTextField(
                        value = uiState.categoryNameInput,
                        onValueChange = viewModel::onCategoryNameChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(if (uiState.editingCategoryId == null) "新增分类名称" else "编辑分类名称")
                        },
                        placeholder = { Text("例如 外卖、宠物、零食") },
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = viewModel::saveCategory,
                            enabled = !uiState.isSavingCategory,
                        ) {
                            Text(
                                if (uiState.isSavingCategory) {
                                    "保存中..."
                                } else {
                                    if (uiState.editingCategoryId == null) "添加分类" else "保存修改"
                                },
                            )
                        }
                        if (uiState.editingCategoryId != null) {
                            TextButton(onClick = viewModel::cancelCategoryEditing) {
                                Text("取消编辑")
                            }
                        }
                    }

                    if (uiState.categories.isEmpty()) {
                        Text(text = "当前没有可管理的分类", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        uiState.categories.forEach { category ->
                            ManagedCategoryRow(
                                category = category,
                                onEdit = { viewModel.startEditingCategory(category.id) },
                                onHide = { viewModel.hideCategory(category.id) },
                            )
                        }
                    }
                }
            }
        }

        item {
            uiState.message?.let { message ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = viewModel::dismissMessage) {
                        Text(message)
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagedCategoryRow(
    category: ManagedCategoryItem,
    onEdit: () -> Unit,
    onHide: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = category.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (category.isDefault) "系统默认分类" else "自定义分类",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!category.isDefault) {
                    TextButton(onClick = onEdit) {
                        Text("编辑")
                    }
                    TextButton(onClick = onHide) {
                        Text("隐藏")
                    }
                }
            }
        }
    }
}
