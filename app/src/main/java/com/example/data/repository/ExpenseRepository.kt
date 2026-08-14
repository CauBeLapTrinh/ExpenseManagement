package com.example.data.repository

import com.example.data.local.BudgetEntity
import com.example.data.local.ExpenseDao
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {

    fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return expenseDao.getAllTransactions()
    }

    fun getTransactionsByMonth(monthYear: String): Flow<List<TransactionEntity>> {
        return expenseDao.getTransactionsByMonth(monthYear)
    }

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return expenseDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        expenseDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        expenseDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        expenseDao.deleteTransactionById(id)
    }

    fun getBudgetForMonth(monthYear: String): Flow<BudgetEntity?> {
        return expenseDao.getBudgetForMonth(monthYear)
    }

    suspend fun setBudgetForMonth(monthYear: String, budgetAmount: Double) {
        expenseDao.insertOrUpdateBudget(BudgetEntity(monthYear = monthYear, monthlyBudget = budgetAmount))
    }

    suspend fun clearAllData() {
        expenseDao.deleteAllTransactions()
        expenseDao.deleteAllBudgets()
    }
}
