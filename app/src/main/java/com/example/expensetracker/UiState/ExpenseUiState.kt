package com.example.expensetracker.UiState

import com.example.expensetracker.data.transaction

data class ExpenseUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val transactions: List<transaction> = emptyList()
)