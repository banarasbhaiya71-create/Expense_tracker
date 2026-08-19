package com.example.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class transactionType {
    INCOME,
    EXPENSE
}

@Entity(tableName = "transactions")
data class transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val amount: Double,
    val type: transactionType
)
