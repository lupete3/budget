package com.example.data.repository

import com.example.data.local.dao.FinanceDao
import com.example.data.local.model.BudgetEntity
import com.example.data.local.model.SavingGoalEntity
import com.example.data.local.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val financeDao: FinanceDao) {

    val allTransactions: Flow<List<TransactionEntity>> = financeDao.getAllTransactions()
    val allBudgets: Flow<List<BudgetEntity>> = financeDao.getAllBudgets()
    val allSavingGoals: Flow<List<SavingGoalEntity>> = financeDao.getAllSavingGoals()

    suspend fun insertTransaction(transaction: TransactionEntity) {
        financeDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        financeDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        financeDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        financeDao.deleteTransactionById(id)
    }

    suspend fun insertBudget(budget: BudgetEntity) {
        financeDao.insertBudget(budget)
    }

    suspend fun deleteBudget(category: String) {
        financeDao.deleteBudget(BudgetEntity(category = category, limitAmount = 0.0, currency = "USD"))
    }

    suspend fun deleteBudgetEntity(budget: BudgetEntity) {
        financeDao.deleteBudget(budget)
    }

    suspend fun insertSavingGoal(goal: SavingGoalEntity) {
        financeDao.insertSavingGoal(goal)
    }

    suspend fun updateSavingGoal(goal: SavingGoalEntity) {
        financeDao.updateSavingGoal(goal)
    }

    suspend fun deleteSavingGoal(goal: SavingGoalEntity) {
        financeDao.deleteSavingGoal(goal)
    }

    suspend fun clearAllData() {
        financeDao.deleteAllTransactions()
        financeDao.deleteAllBudgets()
        financeDao.deleteAllSavingGoals()
    }
}
