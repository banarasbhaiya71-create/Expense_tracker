package com.example.expensetracker

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.expensetracker.Adapter.TransationAdapter
import com.example.expensetracker.DataBase.AppDataBase
import com.example.expensetracker.Repository.TransactionRepository
import com.example.expensetracker.UiState.ExpenseViewModel
import com.example.expensetracker.UiState.ExpenseViewModelFactory
import com.example.expensetracker.data.transaction
import com.example.expensetracker.data.transactionType
import com.example.expensetracker.databinding.ActivityMainBinding
import com.example.expensetracker.databinding.AddViewBinding
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ExpenseViewModel by viewModels {
        val database = AppDataBase.getDataBase(this)
        val repository = TransactionRepository(database.transactionDao())
        ExpenseViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = TransationAdapter(
            onItemClick = { transaction ->
                showTransactionDialog(transaction)
            },
            onSelectionChanged = { isSelected ->
                binding.fabDelete.visibility = if (isSelected) View.VISIBLE else View.GONE
            }
        )

        binding.recyclerView.adapter = adapter

        binding.fabDelete.setOnClickListener {
            val itemsToDelete = adapter.selectedItems.toList()
            itemsToDelete.forEach { transaction ->
                viewModel.deleteTransaction(transaction)
            }
            adapter.clearSelection()
        }

        // Observe UI State
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.transactions)
                    
                    binding.tvTotalBalance.text = String.format(Locale.getDefault(), "$%.2f", state.balance)
                    binding.tvIncome.text = String.format(Locale.getDefault(), "$%.2f", state.totalIncome)
                    binding.tvExpense.text = String.format(Locale.getDefault(), "$%.2f", state.totalExpense)
                }
            }
        }

        binding.fabAdd.setOnClickListener {
            showTransactionDialog()
        }
    }

    private fun showTransactionDialog(existingTransaction: transaction? = null) {
        val dialogBinding = AddViewBinding.inflate(LayoutInflater.from(this))
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        existingTransaction?.let { tx ->
            dialogBinding.apply {
                etTitle.setText(tx.title)
                etDescription.setText(tx.description)
                etAmount.setText(tx.amount.toString())
                if (tx.type == transactionType.INCOME) {
                    rbIncome.isChecked = true
                } else {
                    rbExpense.isChecked = true
                }
                add.text = "Update"
            }
        }

        dialogBinding.add.setOnClickListener {
            val title = dialogBinding.etTitle.text.toString()
            val description = dialogBinding.etDescription.text.toString()
            val amountStr = dialogBinding.etAmount.text.toString()

            if (title.isNotEmpty() && amountStr.isNotEmpty()) {
                val amount = amountStr.toDoubleOrNull() ?: 0.0
                val type = if (dialogBinding.rbIncome.isChecked) transactionType.INCOME else transactionType.EXPENSE
                
                if (existingTransaction != null) {
                    val updatedTransaction = existingTransaction.copy(
                        title = title,
                        description = description,
                        amount = amount,
                        type = type
                    )
                    viewModel.updateTransaction(updatedTransaction)
                } else {
                    val newTransaction = transaction(
                        title = title,
                        description = description,
                        amount = amount,
                        type = type
                    )
                    viewModel.addTransaction(newTransaction)
                }
                dialog.dismiss()
            } else {
                if (title.isEmpty()) dialogBinding.etTitle.error = "Required"
                if (amountStr.isEmpty()) dialogBinding.etAmount.error = "Required"
            }
        }

        dialogBinding.cancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}