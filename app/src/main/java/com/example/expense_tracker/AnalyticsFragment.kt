package com.example.expense_tracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense_tracker.databinding.FragmentAnalyticsBinding

class AnalyticsFragment : Fragment() {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    
    // Use activityViewModels to share data with other fragments
    private val viewModel: TransactionViewModel by activityViewModels()
    private lateinit var adapter: CategorySpendingAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ensure data is refreshed for the current user
        viewModel.refreshUser()

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = CategorySpendingAdapter(emptyList())
        binding.rvCategorySpending.layoutManager = LinearLayoutManager(context)
        binding.rvCategorySpending.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.spendingByCategory.observe(viewLifecycleOwner) { spendingList ->
            if (spendingList.isNullOrEmpty()) {
                binding.tvEmptyAnalytics.visibility = View.VISIBLE
                binding.rvCategorySpending.visibility = View.GONE
            } else {
                binding.tvEmptyAnalytics.visibility = View.GONE
                binding.rvCategorySpending.visibility = View.VISIBLE
                adapter.updateData(spendingList)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
