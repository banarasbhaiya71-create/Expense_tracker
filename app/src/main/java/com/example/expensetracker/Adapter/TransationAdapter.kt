package com.example.expensetracker.Adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.R
import com.example.expensetracker.data.transaction
import com.example.expensetracker.data.transactionType
import java.util.Locale

class TransationAdapter(
    private val onItemClick: (transaction) -> Unit,
    private val onSelectionChanged: (Boolean) -> Unit
) : ListAdapter<transaction, TransationAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    var isSelectionMode = false
    val selectedItems = mutableSetOf<transaction>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = getItem(position)
        holder.bind(transaction)
    }

    inner class TransactionViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.textView)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)

        fun bind(transaction: transaction) {
            tvTitle.text = transaction.title
            tvDescription.text = transaction.description

            // Selection Logic
            checkBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            checkBox.isChecked = selectedItems.contains(transaction)

            // Format amount and styling based on INCOME or EXPENSE
            if (transaction.type == transactionType.INCOME) {
                tvAmount.text = String.format(Locale.getDefault(), "+$%.2f", transaction.amount)
                tvAmount.setTextColor(Color.parseColor("#4CAF50")) // Green
            } else {
                tvAmount.text = String.format(Locale.getDefault(), "-$%.2f", transaction.amount)
                tvAmount.setTextColor(Color.parseColor("#E53935")) // Red
            }

            itemView.setOnClickListener {
                if (isSelectionMode) {
                    toggleSelection(transaction)
                } else {
                    onItemClick(transaction)
                }
            }

            itemView.setOnLongClickListener {
                if (!isSelectionMode) {
                    isSelectionMode = true
                    toggleSelection(transaction)
                    onSelectionChanged(true)
                    notifyDataSetChanged()
                }
                true
            }
        }

        private fun toggleSelection(transaction: transaction) {
            if (selectedItems.contains(transaction)) {
                selectedItems.remove(transaction)
            } else {
                selectedItems.add(transaction)
            }
            notifyItemChanged(adapterPosition)
            if (selectedItems.isEmpty()) {
                isSelectionMode = false
                onSelectionChanged(false)
                notifyDataSetChanged()
            }
        }
    }

    fun clearSelection() {
        isSelectionMode = false
        selectedItems.clear()
        onSelectionChanged(false)
        notifyDataSetChanged()
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<transaction>() {
        override fun areItemsTheSame(oldItem: transaction, newItem: transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: transaction, newItem: transaction): Boolean {
            return oldItem == newItem
        }
    }
}