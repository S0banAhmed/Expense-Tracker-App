package com.example.expense_tracker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.expense_tracker.databinding.ItemCategorySpendingBinding
import java.text.NumberFormat
import java.util.Locale

class CategorySpendingAdapter(private var spending: List<CategorySpending>) :
    RecyclerView.Adapter<CategorySpendingAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCategorySpendingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategorySpendingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = spending[position]
        val maxSpending = spending.maxOfOrNull { it.total } ?: 1.0
        
        holder.binding.apply {
            tvCategoryName.text = item.category
            
            val formatter = NumberFormat.getCurrencyInstance(Locale("en", "PK"))
            tvCategoryAmount.text = formatter.format(item.total).replace("PKR", "PKR ")
            
            pbCategory.max = maxSpending.toInt()
            pbCategory.progress = item.total.toInt()
        }
    }

    override fun getItemCount() = spending.size

    fun updateData(newSpending: List<CategorySpending>) {
        this.spending = newSpending.sortedByDescending { it.total }
        notifyDataSetChanged()
    }
}
