package com.example.expense_tracker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.PropertyName
import java.util.UUID

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userEmail: String = "",
    val title: String = "",
    val category: String = "",
    val amount: Double = 0.0,
    val date: Long = 0,
    
    @get:PropertyName("isIncome") 
    @set:PropertyName("isIncome") 
    @ColumnInfo(name = "isIncome")
    var isIncome: Boolean = false,
    
    @get:PropertyName("isSaving") 
    @set:PropertyName("isSaving") 
    @ColumnInfo(name = "isSaving")
    var isSaving: Boolean = false
)
