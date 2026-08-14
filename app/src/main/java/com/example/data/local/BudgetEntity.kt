package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_budgets")
data class BudgetEntity(
    @PrimaryKey
    val monthYear: String, // e.g. "2026-08"
    val monthlyBudget: Double = 15000000.0 // Default 15,000,000 VND
)
