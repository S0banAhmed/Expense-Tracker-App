package com.example.expense_tracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense_tracker.databinding.FragmentAnalyticsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AnalyticsFragment : Fragment() {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: TransactionViewModel by activityViewModels()
    private lateinit var adapter: TransactionAdapter
    
    private var selectedCalendar = Calendar.getInstance()
    private var allTransactions: List<Transaction> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Update title to Records
        binding.tvTitle.text = "Records"

        setupRecyclerView()
        updateMonthDisplay()
        
        binding.btnSelectMonth.setOnClickListener {
            showMonthYearPicker()
        }

        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            allTransactions = transactions ?: emptyList()
            filterAndDisplayData()
        }
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            onItemClick = { /* Optional: Navigate to edit if needed */ }
        )
        binding.rvMonthlyTransactions.layoutManager = LinearLayoutManager(context)
        binding.rvMonthlyTransactions.adapter = adapter
    }

    private fun showMonthYearPicker() {
        val pickerLayout = layoutInflater.inflate(R.layout.dialog_month_year_picker, null)
        val monthPicker = pickerLayout.findViewById<NumberPicker>(R.id.monthPicker)
        val yearPicker = pickerLayout.findViewById<NumberPicker>(R.id.yearPicker)

        val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        monthPicker.minValue = 0
        monthPicker.maxValue = 11
        monthPicker.displayedValues = months
        monthPicker.value = selectedCalendar.get(Calendar.MONTH)

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        yearPicker.minValue = currentYear - 10
        yearPicker.maxValue = currentYear + 10
        yearPicker.value = selectedCalendar.get(Calendar.YEAR)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Select Month and Year")
            .setView(pickerLayout)
            .setPositiveButton("OK") { _, _ ->
                selectedCalendar.set(Calendar.MONTH, monthPicker.value)
                selectedCalendar.set(Calendar.YEAR, yearPicker.value)
                updateMonthDisplay()
                filterAndDisplayData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateMonthDisplay() {
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        binding.tvSelectedMonth.text = monthYearFormat.format(selectedCalendar.time)
    }

    private fun filterAndDisplayData() {
        val selectedMonth = selectedCalendar.get(Calendar.MONTH)
        val selectedYear = selectedCalendar.get(Calendar.YEAR)

        val filteredTransactions = allTransactions.filter { transaction ->
            val txCal = Calendar.getInstance()
            txCal.timeInMillis = transaction.date
            txCal.get(Calendar.MONTH) == selectedMonth && txCal.get(Calendar.YEAR) == selectedYear
        }

        if (filteredTransactions.isEmpty()) {
            binding.tvNoRecords.visibility = View.VISIBLE
            binding.rvMonthlyTransactions.visibility = View.GONE
            binding.tvMonthIncome.text = formatAmount(0.0)
            binding.tvMonthSpending.text = formatAmount(0.0)
            binding.tvMonthSaving.text = formatAmount(0.0)
        } else {
            binding.tvNoRecords.visibility = View.GONE
            binding.rvMonthlyTransactions.visibility = View.VISIBLE
            
            val income = filteredTransactions.filter { it.isIncome }.sumOf { it.amount }
            val spending = filteredTransactions.filter { !it.isIncome && !it.isSaving }.sumOf { it.amount }
            val saving = filteredTransactions.filter { it.isSaving }.sumOf { it.amount }

            binding.tvMonthIncome.text = formatAmount(income)
            binding.tvMonthSpending.text = formatAmount(spending)
            binding.tvMonthSaving.text = formatAmount(saving)

            adapter.updateData(filteredTransactions)
        }
    }

    private fun formatAmount(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "PK"))
        return formatter.format(amount).replace("PKR", "Rs")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
