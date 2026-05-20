package com.example.expense_tracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expense_tracker.databinding.FragmentDashboardBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TransactionViewModel by activityViewModels()
    private lateinit var adapter: TransactionAdapter
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())
        auth = FirebaseAuth.getInstance()

        viewModel.refreshUser()

        setupRecyclerView()
        observeViewModel()
        updateUserInfo()

        binding.tvViewAll.setOnClickListener {
            findNavController().navigate(R.id.action_DashboardFragment_to_HistoryFragment)
        }
        
        binding.btnReconcile.text = "ADD AMOUNT"
        binding.btnReconcile.setOnClickListener {
            showAddAmountDialog()
        }

        binding.ivProfileHeader.setOnClickListener {
            findNavController().navigate(R.id.SettingsFragment)
        }
    }

    private fun updateUserInfo() {
        val name = auth.currentUser?.displayName ?: preferenceManager.userName ?: "User"
        binding.tvDashboardTitle.text = name.uppercase()
    }

    private fun showAddAmountDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_amount, null)
        val etAmount = dialogView.findViewById<EditText>(R.id.et_dialog_amount)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Manual Amount")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val amountStr = etAmount.text.toString()
                val amount = amountStr.toDoubleOrNull() ?: 0.0
                if (amount > 0) {
                    val userEmail = auth.currentUser?.email ?: preferenceManager.userEmail ?: ""
                    if (userEmail.isEmpty()) {
                        Toast.makeText(requireContext(), "User session error. Please login again.", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    
                    val incomeEntry = Transaction(
                        userEmail = userEmail,
                        title = "Manual Income/Cash",
                        category = "Income",
                        amount = amount,
                        date = System.currentTimeMillis(),
                        isIncome = true,
                        isSaving = false
                    )
                    viewModel.insert(incomeEntry)
                    Toast.makeText(requireContext(), "Amount added and synced!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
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
        binding.rvRecentTransactions.layoutManager = LinearLayoutManager(context)
        binding.rvRecentTransactions.adapter = adapter
    }

    private fun showDeleteDialog(transaction: Transaction) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete this record?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.delete(transaction)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeViewModel() {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "PK"))

        viewModel.recentTransactions.observe(viewLifecycleOwner) { transactions ->
            adapter.updateData(transactions)
        }

        viewModel.totalSaving.observe(viewLifecycleOwner) { saving ->
            val totalSav = saving ?: 0.0
            binding.tvTotalSaved.text = formatter.format(totalSav).replace("PKR", "PKR ")
        }

        viewModel.totalExpense.observe(viewLifecycleOwner) { expense ->
            val totalExp = expense ?: 0.0
            binding.tvTotalSpent.text = formatter.format(totalExp).replace("PKR", "PKR ")
        }

        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            val income = transactions.filter { it.isIncome }.sumOf { it.amount }
            val spent = transactions.filter { !it.isIncome && !it.isSaving }.sumOf { it.amount }
            val saved = transactions.filter { it.isSaving }.sumOf { it.amount }
            
            val balance = income - spent - saved
            binding.tvTotalBalance.text = formatter.format(balance).replace("PKR", "PKR ")
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshUser()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
