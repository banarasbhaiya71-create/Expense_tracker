package com.example.expensetracker.Repository

import com.example.expensetracker.Dao.TransactionDao
import com.example.expensetracker.data.transaction

class TransactionRepository(private val transactionDao: TransactionDao) {

    val allTransactions = transactionDao.getAllTransactions()

    suspend fun insertTransaction(transaction: transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: transaction) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: transaction) {
        transactionDao.deleteTransaction(transaction)
    }

}