package com.example.ledgerapp.common

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun formatCents(amountInCents: Long): String {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.CHINA).apply {
        currency = Currency.getInstance("CNY")
    }
    return currencyFormat.format(amountInCents / 100.0)
}
