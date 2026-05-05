package com.example.expensetracker.ui.screens.addtransaction

import androidx.lifecycle.ViewModel
import com.example.expensetracker.domain.usecase.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransactionUseCase: AddTransactionUseCase
) : ViewModel() {
    // Logic to add transaction
}
