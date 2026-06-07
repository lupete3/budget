package com.example.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // "REVENU" or "DEPENSE"
    val amount: Double,
    val currency: String, // "USD" or "CDF"
    val category: String,
    val description: String,
    val date: Long // Timestamp in ms
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val category: String, // One budget per category
    val limitAmount: Double,
    val currency: String // "USD" or "CDF"
)

@Entity(tableName = "saving_goals")
data class SavingGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val currency: String // "USD" or "CDF"
)
