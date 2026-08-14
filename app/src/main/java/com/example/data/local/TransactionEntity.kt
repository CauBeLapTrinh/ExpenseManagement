package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Category
import com.example.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val categoryColorHex: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String, // YYYY-MM-DD
    val monthYear: String   // YYYY-MM
) {
    val transactionType: TransactionType
        get() = if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE

    val category: Category
        get() = Category.findById(categoryId) ?: Category(
            id = categoryId,
            nameVi = categoryName,
            nameEn = categoryName,
            type = transactionType,
            iconName = categoryIcon,
            colorHex = categoryColorHex
        )
}
