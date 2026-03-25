package com.example.ledgerapp.ui.screen.autoimportreview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.data.local.model.AutoImportReviewItem
import com.example.ledgerapp.data.repository.AutoImportReviewStatus
import com.example.ledgerapp.ui.screen.autoimportreview.model.AutoImportReviewUiState
import com.example.ledgerapp.ui.screen.autoimportreview.viewmodel.AutoImportReviewViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AutoImportReviewScreen(
    onEditTransaction: (Long) -> Unit,
    viewModel: AutoImportReviewViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
    ) {
        item {
            Text(text = "自动导入审核", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            StatusFilterRow(
                uiState = uiState,
                onSelected = viewModel::onStatusSelected,
            )
        }
        item {
            Text(
                text = "当前共 ${uiState.items.size} 条自动导入记录",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (uiState.items.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "还没有自动导入记录，开启通知权限后可以回来审核。",
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(uiState.items, key = { it.id }) { item ->
            ReviewCard(
                item = item,
                onConfirm = { viewModel.confirm(item.id) },
                onEdit = { onEditTransaction(item.transactionId) },
                onRevoke = { viewModel.revoke(item.id) },
            )
        }
        item {
            uiState.message?.let { message ->
                TextButton(onClick = viewModel::dismissMessage) {
                    Text(message)
                }
            }
        }
    }
}

@Composable
private fun StatusFilterRow(
    uiState: AutoImportReviewUiState,
    onSelected: (String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "筛选状态", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.statusOptions, key = { it.label }) { option ->
                FilterChip(
                    selected = uiState.selectedStatus == option.value,
                    onClick = { onSelected(option.value) },
                    label = { Text(option.label) },
                )
            }
        }
    }
}

@Composable
private fun ReviewCard(
    item: AutoImportReviewItem,
    onConfirm: () -> Unit,
    onEdit: () -> Unit,
    onRevoke: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.sourceApp,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = statusLabel(item.status),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = if (item.type == TransactionType.EXPENSE) {
                    "-${formatCents(item.amountInCents)}"
                } else {
                    "+${formatCents(item.amountInCents)}"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(text = "分类：${item.categoryName}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "时间：${formatDateTime(item.occurredAt)}", style = MaterialTheme.typography.bodySmall)
            Text(text = "摘要：${item.rawSummary}", style = MaterialTheme.typography.bodySmall)
            if (item.note.isNotBlank()) {
                Text(text = "备注：${item.note}", style = MaterialTheme.typography.bodySmall)
            }
            if (item.reviewedAt != null) {
                Text(
                    text = "处理时间：${formatDateTime(item.reviewedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (item.status == AutoImportReviewStatus.PENDING && !item.transactionDeleted) {
                    TextButton(onClick = onConfirm) {
                        Text("确认")
                    }
                    TextButton(onClick = onEdit) {
                        Text("编辑")
                    }
                    TextButton(onClick = onRevoke) {
                        Text("撤销")
                    }
                } else if (item.status == AutoImportReviewStatus.CONFIRMED && !item.transactionDeleted) {
                    TextButton(onClick = onEdit) {
                        Text("编辑")
                    }
                }
            }
        }
    }
}

private fun statusLabel(status: String): String {
    return when (status) {
        AutoImportReviewStatus.PENDING -> "待确认"
        AutoImportReviewStatus.CONFIRMED -> "已确认"
        AutoImportReviewStatus.REVOKED -> "已撤销"
        else -> status
    }
}

private fun formatDateTime(timestamp: Long): String {
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}