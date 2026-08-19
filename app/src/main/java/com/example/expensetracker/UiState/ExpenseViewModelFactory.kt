package com.example.expensetracker.UiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.Repository.TransactionRepository

class ExpenseViewModelFactory(private val transactionRepository: TransactionRepository) : ViewModelProvider.Factory {

    override fun <T: ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(transactionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")

    }
}