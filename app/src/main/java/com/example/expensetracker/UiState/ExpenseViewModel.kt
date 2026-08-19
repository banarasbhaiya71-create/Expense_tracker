package com.example.expensetracker.UiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.Repository.TransactionRepository
import com.example.expensetracker.data.transaction
import com.example.expensetracker.data.transactionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(private val transactionRepository: TransactionRepository) : ViewModel()  {

    val uiState: StateFlow<ExpenseUiState> = transactionRepository.allTransactions.map{
        transaction ->

        val income = transaction.filter { it.type == transactionType.INCOME }.sumOf { it.amount }
        val expense = transaction.filter { it.type == transactionType.EXPENSE }.sumOf { it.amount }
        val balance = income - expense

        ExpenseUiState(
            totalIncome = income,
            totalExpense = expense,
            balance = balance,
            transactions = transaction
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExpenseUiState()
    )

    fun addTransaction(transaction: transaction) {
        viewModelScope.launch {
            transactionRepository.insertTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: transaction) {
        viewModelScope.launch {
            transactionRepository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }

    }
}