package com.example.ledgerapp.common

data class SeedCategory(
    val name: String,
    val type: String,
    val icon: String,
    val color: String,
    val sortOrder: Int,
)

object DefaultCategories {
    val all = listOf(
        SeedCategory("餐饮", TransactionType.EXPENSE, "food", "#E97D63", 0),
        SeedCategory("交通", TransactionType.EXPENSE, "transport", "#1747A6", 1),
        SeedCategory("购物", TransactionType.EXPENSE, "shopping", "#E2A93B", 2),
        SeedCategory("日用", TransactionType.EXPENSE, "daily", "#6FA57A", 3),
        SeedCategory("娱乐", TransactionType.EXPENSE, "fun", "#9C6ADE", 4),
        SeedCategory("医疗", TransactionType.EXPENSE, "medical", "#D45A7A", 5),
        SeedCategory("住房", TransactionType.EXPENSE, "home", "#7E8799", 6),
        SeedCategory("其他", TransactionType.EXPENSE, "other", "#8F8F8F", 7),
        SeedCategory("工资", TransactionType.INCOME, "salary", "#2E9B6C", 0),
        SeedCategory("奖金", TransactionType.INCOME, "bonus", "#2A7BD6", 1),
        SeedCategory("兼职", TransactionType.INCOME, "part_time", "#C98A27", 2),
        SeedCategory("理财", TransactionType.INCOME, "finance", "#8859D0", 3),
        SeedCategory("其他", TransactionType.INCOME, "other", "#8F8F8F", 4),
    )
}
