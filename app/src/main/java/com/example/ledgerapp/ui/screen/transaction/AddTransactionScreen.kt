package com.example.ledgerapp.ui.screen.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.ui.screen.transaction.model.CategoryOption
import com.example.ledgerapp.ui.screen.transaction.viewmodel.AddTransactionViewModel

@Composable
fun AddTransactionScreen(
    viewModel: AddTransactionViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (uiState.isEditMode) "编辑记账" else "新增记账",
            style = MaterialTheme.typography.headlineSmall,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (uiState.isLoading) {
                    Text(text = "正在加载记录...", style = MaterialTheme.typography.bodyMedium)
                    return@Column
                }
                TypeSelector(
                    selectedType = uiState.selectedType,
                    onSelected = viewModel::onTypeSelected,
                )
                CategorySelector(
                    categories = uiState.categories,
                    selectedCategoryId = uiState.selectedCategoryId,
                    onSelected = viewModel::onCategorySelected,
                )
                OutlinedTextField(
                    value = uiState.amountInput,
                    onValueChange = viewModel::onAmountChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("金额") },
                    placeholder = { Text("例如 32.50") },
                )
                OutlinedTextField(
                    value = uiState.noteInput,
                    onValueChange = viewModel::onNoteChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("备注") },
                    placeholder = { Text("例如 午餐") },
                )
                Button(
                    onClick = viewModel::saveTransaction,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSaving,
                ) {
                    Text(
                        if (uiState.isSaving) {
                            if (uiState.isEditMode) "更新中..." else "保存中..."
                        } else {
                            if (uiState.isEditMode) "保存修改" else "保存"
                        },
                    )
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

@Composable
private fun TypeSelector(
    selectedType: String,
    onSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "类型", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedType == TransactionType.EXPENSE,
                onClick = { onSelected(TransactionType.EXPENSE) },
                label = { Text("支出") },
            )
            FilterChip(
                selected = selectedType == TransactionType.INCOME,
                onClick = { onSelected(TransactionType.INCOME) },
                label = { Text("收入") },
            )
        }
    }
}

@Composable
private fun CategorySelector(
    categories: List<CategoryOption>,
    selectedCategoryId: Long?,
    onSelected: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "分类", style = MaterialTheme.typography.titleMedium)
        if (categories.isEmpty()) {
            Text(text = "当前类型还没有可用分类")
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { onSelected(category.id) },
                        label = { Text(category.name) },
                    )
                }
            }
        }
    }
}
