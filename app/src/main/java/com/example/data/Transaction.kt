package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String, // Shopping, Dining, Salary, Entertainment, Bills, Utilities
    val type: String, // INCOME or EXPENSE
    val timestamp: Long = System.currentTimeMillis()
)
