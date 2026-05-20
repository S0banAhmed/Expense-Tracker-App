package com.example.expense_tracker

import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.expense_tracker.databinding.FragmentAddTransactionBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!
    
    // Shared ViewModel for sync
    private val viewModel: TransactionViewModel by activityViewModels()
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var auth: FirebaseAuth
    
    private enum class EntryType { SPEND, SAVE, INCOME }
    private var currentType = EntryType.SPEND
    
    private var selectedDate = Calendar.getInstance()
    private var existingTransaction: Transaction? = null
    private var transactionId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())
        auth = FirebaseAuth.getInstance()

        transactionId = arguments?.getString("transactionId")

        setupSpinner()
        setupDatePicker()

        transactionId?.let { id ->
            loadTransaction(id)
        }

        binding.btnSaveTransaction.setOnClickListener {
            saveTransaction()
        }

        binding.btnSpend.setOnClickListener {
            updateUIForType(EntryType.SPEND)
        }

        binding.btnSave.setOnClickListener {
            updateUIForType(EntryType.SAVE)
        }

        binding.btnIncome.setOnClickListener {
            updateUIForType(EntryType.INCOME)
        }
        
        if (transactionId == null) {
            updateUIForType(EntryType.SPEND)
        }
    }

    private fun loadTransaction(id: String) {
        lifecycleScope.launch {
            val transaction = viewModel.getTransactionById(id)
            if (transaction != null) {
                existingTransaction = transaction
                binding.etAmount.setText(transaction.amount.toString())
                binding.etNote.setText(transaction.title)
                
                selectedDate.timeInMillis = transaction.date
                updateDateLabel()
                
                val categories = resources.getStringArray(R.array.categories_array)
                val index = categories.indexOf(transaction.category)
                if (index >= 0) {
                    binding.spinnerType.setText(transaction.category, false)
                }
                
                val type = when {
                    transaction.isIncome -> EntryType.INCOME
                    transaction.isSaving -> EntryType.SAVE
                    else -> EntryType.SPEND
                }
                updateUIForType(type)
                
                binding.btnSaveTransaction.text = "UPDATE TRANSACTION"
                binding.tvEntryTitle.text = "Update Entry"
            }
        }
    }

    private fun setupDatePicker() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            selectedDate.set(Calendar.YEAR, year)
            selectedDate.set(Calendar.MONTH, month)
            selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateLabel()
        }

        binding.etDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                dateSetListener,
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        updateDateLabel()
    }

    private fun updateDateLabel() {
        val myFormat = "MM/dd/yyyy"
        val sdf = SimpleDateFormat(myFormat, Locale.getDefault())
        binding.etDate.setText(sdf.format(selectedDate.time))
    }

    private fun setupSpinner() {
        val categories = resources.getStringArray(R.array.categories_array)
        val adapter = ArrayAdapter(requireContext(), R.layout.item_spinner, categories)
        binding.spinnerType.setAdapter(adapter)
        binding.spinnerType.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
        
        if (categories.isNotEmpty() && existingTransaction == null) {
            binding.spinnerType.setText(categories[0], false)
        }
    }

    private fun updateUIForType(type: EntryType) {
        currentType = type
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.primary_green)
        val whiteColor = ContextCompat.getColor(requireContext(), R.color.white)
        val blackColor = ContextCompat.getColor(requireContext(), R.color.black)

        binding.btnSpend.backgroundTintList = ColorStateList.valueOf(whiteColor)
        binding.btnSpend.setTextColor(blackColor)
        binding.btnSave.backgroundTintList = ColorStateList.valueOf(whiteColor)
        binding.btnSave.setTextColor(blackColor)
        binding.btnIncome.backgroundTintList = ColorStateList.valueOf(whiteColor)
        binding.btnIncome.setTextColor(blackColor)

        when (type) {
            EntryType.SPEND -> {
                binding.btnSpend.backgroundTintList = ColorStateList.valueOf(primaryColor)
                binding.btnSpend.setTextColor(whiteColor)
            }
            EntryType.SAVE -> {
                binding.btnSave.backgroundTintList = ColorStateList.valueOf(primaryColor)
                binding.btnSave.setTextColor(whiteColor)
            }
            EntryType.INCOME -> {
                binding.btnIncome.backgroundTintList = ColorStateList.valueOf(primaryColor)
                binding.btnIncome.setTextColor(whiteColor)
            }
        }
    }

    private fun saveTransaction() {
        val amountStr = binding.etAmount.text.toString()
            .replace("PKR", "")
            .replace(",", "")
            .trim()
            
        val amount = amountStr.toDoubleOrNull()
        val category = binding.spinnerType.text.toString()
        val note = binding.etNote.text.toString()
        
        val userEmail = auth.currentUser?.email ?: preferenceManager.userEmail ?: ""
        
        if (userEmail.isEmpty()) {
            Toast.makeText(requireContext(), "User session error. Please login again.", Toast.LENGTH_SHORT).show()
            return
        }

        if (amount == null || amount <= 0) {
            Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        val transaction = Transaction(
            id = existingTransaction?.id ?: UUID.randomUUID().toString(),
            userEmail = userEmail,
            title = if (note.isEmpty()) category else note,
            category = if (currentType == EntryType.INCOME) "Income" else category,
            amount = amount,
            date = selectedDate.timeInMillis,
            isIncome = currentType == EntryType.INCOME,
            isSaving = currentType == EntryType.SAVE
        )

        if (existingTransaction != null) {
            viewModel.update(transaction)
            Toast.makeText(requireContext(), "Entry Updated", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.insert(transaction)
            Toast.makeText(requireContext(), "Entry Saved", Toast.LENGTH_SHORT).show()
        }

        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
