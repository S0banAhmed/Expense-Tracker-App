package com.example.expense_tracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.expense_tracker.databinding.ItemTransactionBinding
import com.example.expense_tracker.databinding.ItemTransactionHeaderBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

sealed class TransactionListItem {
    data class Header(val title: String) : TransactionListItem()
    data class TransactionItem(val transaction: Transaction) : TransactionListItem()
}

class TransactionAdapter(
    private var items: List<TransactionListItem> = emptyList(),
    private val onItemClick: (Transaction) -> Unit = {},
    private val onLongClick: (Transaction) -> Unit = {}
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_TRANSACTION = 1
    }

    class TransactionViewHolder(val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    class HeaderViewHolder(val binding: ItemTransactionHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is TransactionListItem.Header -> TYPE_HEADER
            is TransactionListItem.TransactionItem -> TYPE_TRANSACTION
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(ItemTransactionHeaderBinding.inflate(inflater, parent, false))
            else -> TransactionViewHolder(ItemTransactionBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is HeaderViewHolder && item is TransactionListItem.Header) {
            holder.binding.tvHeaderTitle.text = item.title
        } else if (holder is TransactionViewHolder && item is TransactionListItem.TransactionItem) {
            val transaction = item.transaction
            holder.binding.apply {
                tvTransactionTitle.text = transaction.title
                tvTransactionCategory.text = if (transaction.isSaving) "Savings" else transaction.category
                
                val formatter = NumberFormat.getCurrencyInstance(Locale("en", "PK"))
                val amountFormatted = formatter.format(transaction.amount).replace("PKR", "PKR ")
                
                val amountText = when {
                    transaction.isIncome -> "+ $amountFormatted"
                    transaction.isSaving -> "S $amountFormatted"
                    else -> "- $amountFormatted"
                }
                tvTransactionAmount.text = amountText
                
                val color = when {
                    transaction.isIncome -> ContextCompat.getColor(root.context, R.color.income_green)
                    transaction.isSaving -> ContextCompat.getColor(root.context, R.color.primary_green)
                    else -> ContextCompat.getColor(root.context, R.color.expense_red)
                }
                tvTransactionAmount.setTextColor(color)
                
                val iconRes = when {
                    transaction.isIncome -> R.drawable.ic_bank
                    transaction.isSaving -> R.drawable.ic_bank
                    else -> R.drawable.ic_wallet
                }
                ivTransactionIcon.setImageResource(iconRes)
                
                root.setOnClickListener {
                    onItemClick(transaction)
                }
                
                root.setOnLongClickListener {
                    onLongClick(transaction)
                    true
                }
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateData(transactions: List<Transaction>) {
        val groupedItems = mutableListOf<TransactionListItem>()
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("MMMM dd", Locale.getDefault())
        val today = dateFormat.format(Date())
        val yesterday = dateFormat.format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))

        val grouped = transactions.groupBy { dateFormat.format(Date(it.date)) }
        
        grouped.forEach { (dateKey, list) ->
            val headerTitle = when (dateKey) {
                today -> "TODAY"
                yesterday -> "YESTERDAY"
                else -> displayFormat.format(Date(list[0].date)).uppercase()
            }
            groupedItems.add(TransactionListItem.Header(headerTitle))
            list.forEach { groupedItems.add(TransactionListItem.TransactionItem(it)) }
        }

        this.items = groupedItems
        notifyDataSetChanged()
    }
}
