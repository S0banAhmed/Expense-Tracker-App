package com.example.expense_tracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense_tracker.databinding.FragmentHistoryBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TransactionViewModel by activityViewModels()
    private lateinit var adapter: TransactionAdapter
    
    private var allTransactionsList: List<Transaction> = emptyList()
    private var currentFilter: String = "All"
    private var selectedDate: Calendar? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        setupSearch()
        setupFilters()
        setupDateFilter()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            onItemClick = { transaction ->
                val bundle = Bundle().apply {
                    putString("transactionId", transaction.id)
                }
                findNavController().navigate(R.id.AddTransactionFragment, bundle)
            },
            onLongClick = { transaction ->
                showDeleteDialog(transaction)
            }
        )
        binding.rvHistory.layoutManager = LinearLayoutManager(context)
        binding.rvHistory.adapter = adapter
    }

    private fun setupDateFilter() {
        binding.ivDateFilter.setOnClickListener {
            val calendar = selectedDate ?: Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val newDate = Calendar.getInstance()
                    newDate.set(year, month, dayOfMonth)
                    selectedDate = newDate
                    applyFilterAndSearch()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.tvClearDate.setOnClickListener {
            selectedDate = null
            applyFilterAndSearch()
        }
    }

    private fun showDeleteDialog(transaction: Transaction) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Transaction")
            .setMessage("Remove this record? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.delete(transaction)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            allTransactionsList = transactions
            applyFilterAndSearch()
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilterAndSearch()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilters() {
        binding.btnFilterAll.setOnClickListener { updateFilterState("All") }
        binding.btnFilterIncome.setOnClickListener { updateFilterState("Income") }
        binding.btnFilterSaving.setOnClickListener { updateFilterState("Saving") }
        binding.btnFilterExpenses.setOnClickListener { updateFilterState("Expenses") }
    }

    private fun updateFilterState(filter: String) {
        currentFilter = filter

        val white = ContextCompat.getColor(requireContext(), R.color.white)
        val primary = ContextCompat.getColor(requireContext(), R.color.primary_green)
        val textGrey = ContextCompat.getColor(requireContext(), R.color.text_grey)

        binding.btnFilterAll.setBackgroundColor(if (filter == "All") primary else white)
        binding.btnFilterAll.setTextColor(if (filter == "All") white else textGrey)

        binding.btnFilterIncome.setBackgroundColor(if (filter == "Income") primary else white)
        binding.btnFilterIncome.setTextColor(if (filter == "Income") white else textGrey)

        binding.btnFilterSaving.setBackgroundColor(if (filter == "Saving") primary else white)
        binding.btnFilterSaving.setTextColor(if (filter == "Saving") white else textGrey)

        binding.btnFilterExpenses.setBackgroundColor(if (filter == "Expenses") primary else white)
        binding.btnFilterExpenses.setTextColor(if (filter == "Expenses") white else textGrey)

        applyFilterAndSearch()
    }

    private fun applyFilterAndSearch() {
        val query = binding.etSearch.text.toString().lowercase()
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        
        if (selectedDate != null) {
            binding.llSelectedDate.visibility = View.VISIBLE
            binding.tvSelectedDate.text = "Date: ${sdf.format(selectedDate!!.time)}"
        } else {
            binding.llSelectedDate.visibility = View.GONE
        }

        val filteredList = allTransactionsList.filter { transaction ->
            val matchesQuery = transaction.title.lowercase().contains(query) ||
                               transaction.category.lowercase().contains(query)

            val matchesFilter = when (currentFilter) {
                "Income" -> transaction.isIncome
                "Saving" -> transaction.isSaving
                "Expenses" -> !transaction.isIncome && !transaction.isSaving
                else -> true
            }

            val matchesDate = if (selectedDate != null) {
                val txDate = Calendar.getInstance()
                txDate.timeInMillis = transaction.date
                txDate.get(Calendar.YEAR) == selectedDate!!.get(Calendar.YEAR) &&
                txDate.get(Calendar.DAY_OF_YEAR) == selectedDate!!.get(Calendar.DAY_OF_YEAR)
            } else {
                true
            }

            matchesQuery && matchesFilter && matchesDate
        }
        
        adapter.updateData(filteredList)
        binding.tvEmptyState.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
