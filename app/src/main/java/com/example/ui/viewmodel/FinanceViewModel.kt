package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsManager
import com.example.data.local.model.BudgetEntity
import com.example.data.local.model.SavingGoalEntity
import com.example.data.local.model.TransactionEntity
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(database.financeDao())
    val settingsManager = SettingsManager(application)

    // Exposed Flows from repository
    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<BudgetEntity>> = repository.allBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingGoals: StateFlow<List<SavingGoalEntity>> = repository.allSavingGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Exposed Settings Flows
    val theme: StateFlow<String> = settingsManager.theme
    val defaultCurrency: StateFlow<String> = settingsManager.defaultCurrency
    val exchangeRate: StateFlow<Double> = settingsManager.exchangeRate
    val isAdMobEnabled: StateFlow<Boolean> = settingsManager.isAdMobEnabled

    // AdMob interstitial simulation counter
    private val _adActionCount = MutableStateFlow(0)
    val adActionCount: StateFlow<Int> = _adActionCount

    private val _showInterstitial = MutableStateFlow(false)
    val showInterstitial: StateFlow<Boolean> = _showInterstitial

    fun incrementAdAction() {
        if (!isAdMobEnabled.value) return
        val count = _adActionCount.value + 1
        _adActionCount.value = count
        if (count >= 5) {
            _showInterstitial.value = true
            _adActionCount.value = 0
        }
    }

    fun dismissInterstitial() {
        _showInterstitial.value = false
    }

    // Convert amount helper: from target currency to default currency
    fun convertValue(amount: Double, fromCurrency: String, targetCurrency: String): Double {
        if (fromCurrency == targetCurrency) return amount
        val rate = exchangeRate.value
        return if (fromCurrency == "USD" && targetCurrency == "CDF") {
            amount * rate
        } else if (fromCurrency == "CDF" && targetCurrency == "USD") {
            if (rate > 0) amount / rate else amount
        } else {
            amount
        }
    }

    // Calculate currency formatting
    fun formatCurrency(amount: Double, currency: String): String {
        return if (currency == "USD") {
            String.format(Locale.US, "$%.2f", amount)
        } else {
            String.format(Locale.FRANCE, "%,.0f FC", amount)
        }
    }

    // Quick calculations for Dashboard based on default selected currency
    fun getFinancialSummary(targetCurrency: String): FinancialSummary {
        val txs = transactions.value
        var totalIncome = 0.0
        var totalExpense = 0.0

        for (tx in txs) {
            val converted = convertValue(tx.amount, tx.currency, targetCurrency)
            if (tx.type == "REVENU") {
                totalIncome += converted
            } else {
                totalExpense += converted
            }
        }
        val balance = totalIncome - totalExpense

        return FinancialSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = balance
        )
    }

    // Budget helper: Calculate expenditures inside category for current month
    fun getCategoryExpenditure(category: String, currency: String): Double {
        val txs = transactions.value
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        var total = 0.0
        for (tx in txs) {
            if (tx.type == "DEPENSE" && tx.category.lowercase() == category.lowercase()) {
                cal.timeInMillis = tx.date
                if (cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear) {
                    total += convertValue(tx.amount, tx.currency, currency)
                }
            }
        }
        return total
    }

    // Weekly trend difference percentage logic: calculates current vs previous 7 days expenses
    fun getWeeklyExpenseTrend(targetCurrency: String): Int {
        val txs = transactions.value
        val now = System.currentTimeMillis()
        val dayMs = 24 * 60 * 60 * 1000L
        val weekMs = 7 * dayMs

        var currentWeekTotal = 0.0
        var previousWeekTotal = 0.0

        for (tx in txs) {
            if (tx.type == "DEPENSE") {
                val age = now - tx.date
                val converted = convertValue(tx.amount, tx.currency, targetCurrency)
                if (age <= weekMs) {
                    currentWeekTotal += converted
                } else if (age <= 2 * weekMs) {
                    previousWeekTotal += converted
                }
            }
        }

        if (previousWeekTotal == 0.0) {
            return if (currentWeekTotal > 0.0) 100 else 0
        }
        return (((currentWeekTotal - previousWeekTotal) / previousWeekTotal) * 100).toInt()
    }

    // Average daily expense in current month
    fun getAverageDailySpendInCurrentMonth(targetCurrency: String): Double {
        val txs = transactions.value
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)

        var total = 0.0
        for (tx in txs) {
            if (tx.type == "DEPENSE") {
                cal.timeInMillis = tx.date
                if (cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear) {
                    total += convertValue(tx.amount, tx.currency, targetCurrency)
                }
            }
        }
        return if (dayOfMonth > 0) total / dayOfMonth else total
    }

    // Sparkline dataset: last 7 days of expenses (day-wise totals)
    fun getLast7DaysExpenses(targetCurrency: String): List<Float> {
        val txs = transactions.value
        val now = System.currentTimeMillis()
        val dayMs = 24 * 60 * 60 * 1000L
        val list = MutableList(7) { 0.0f }

        val cal = Calendar.getInstance()
        cal.timeInMillis = now
        // Clear time variables to align strictly to date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val midnightToday = cal.timeInMillis

        for (tx in txs) {
            if (tx.type == "DEPENSE") {
                val age = midnightToday - tx.date
                val dayIndex = 6 - (age / dayMs).toInt()
                if (dayIndex in 0..6) {
                    list[dayIndex] += convertValue(tx.amount, tx.currency, targetCurrency).toFloat()
                }
            }
        }
        return list
    }

    // Automated Insights messages
    fun getFintechInsights(targetCurrency: String): List<String> {
        val insights = mutableListOf<String>()
        val txs = transactions.value
        val summary = getFinancialSummary(targetCurrency)

        if (txs.isEmpty()) {
            insights.add("Bienvenue sur MoneyFlow! Enregistrez votre première transaction pour obtenir des analyses.")
            return insights
        }

        // 1. Savings potential
        if (summary.totalIncome > 0) {
            val savingRate = (summary.balance / summary.totalIncome) * 100
            if (savingRate > 20) {
                insights.add("Excellent! Vous épargnez ${String.format(Locale.getDefault(), "%.1f", savingRate)}% de vos revenus.")
            } else if (savingRate < 5 && savingRate >= 0) {
                insights.add("Attention : Vos économies représentent moins de 5% de vos revenus. Pensez à limiter les dépenses secondaires.")
            } else if (savingRate < 0) {
                insights.add("Alerte: Vos dépenses dépassent vos revenus. Pensez à revoir votre budget mensuel.")
            }
        }

        // 2. High spending categories
        val categoryExpenses = txs.filter { it.type == "DEPENSE" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { convertValue(it.amount, it.currency, targetCurrency) } }

        if (categoryExpenses.isNotEmpty()) {
            val highest = categoryExpenses.maxByOrNull { it.value }
            val totalSpent = categoryExpenses.values.sum()
            if (highest != null && totalSpent > 0.0) {
                val pct = (highest.value / totalSpent) * 100
                if (pct > 30) {
                    insights.add("La catégorie '${highest.key}' représente ${pct.toInt()}% de vos dépenses. C'est votre pôle de dépense principal.")
                }
            }
        }

        // 3. Goal tracker insights
        val goals = savingGoals.value
        for (g in goals) {
            val progress = (g.currentAmount / g.targetAmount) * 100
            if (progress >= 100.0) {
                insights.add("Félicitations! Objectif atteint : '${g.title}'.")
            } else if (progress >= 75.0) {
                insights.add("Presque là! Votre objectif '${g.title}' est complété à ${progress.toInt()}%.")
            }
        }

        // 4. Trend insight
        val weeklyDelta = getWeeklyExpenseTrend(targetCurrency)
        if (weeklyDelta > 15) {
            insights.add("Vos dépenses de cette semaine sont supérieures de $weeklyDelta% par rapport à la semaine dernière.")
        } else if (weeklyDelta < -15) {
            insights.add("Superbe! Vos dépenses ont diminué de ${-weeklyDelta}% cette semaine.")
        }

        if (insights.isEmpty()) {
            insights.add("Vos finances sont stables. Continuez à enregistrer régulièrement vos flux de trésorerie.")
        }

        return insights
    }

    // CRUD Transactions
    fun addTransaction(type: String, amount: Double, currency: String, category: String, description: String, date: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.insertTransaction(
                TransactionEntity(
                    type = type,
                    amount = amount,
                    currency = currency,
                    category = category,
                    description = description,
                    date = date
                )
            )
            incrementAdAction()
        }
    }

    fun updateTransaction(id: Long, type: String, amount: Double, currency: String, category: String, description: String, date: Long) {
        viewModelScope.launch {
            repository.updateTransaction(
                TransactionEntity(
                    id = id,
                    type = type,
                    amount = amount,
                    currency = currency,
                    category = category,
                    description = description,
                    date = date
                )
            )
            incrementAdAction()
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            incrementAdAction()
        }
    }

    fun setBudget(category: String, limitAmount: Double, currency: String) {
        viewModelScope.launch {
            repository.insertBudget(
                BudgetEntity(
                    category = category,
                    limitAmount = limitAmount,
                    currency = currency
                )
            )
        }
    }

    fun deleteBudget(category: String) {
        viewModelScope.launch {
            repository.deleteBudget(category)
        }
    }

    fun addSavingGoal(title: String, targetAmount: Double, currentAmount: Double, currency: String) {
        viewModelScope.launch {
            repository.insertSavingGoal(
                SavingGoalEntity(
                    title = title,
                    targetAmount = targetAmount,
                    currentAmount = currentAmount,
                    currency = currency
                )
            )
        }
    }

    fun updateSavingProgress(goal: SavingGoalEntity, addedAmount: Double) {
        viewModelScope.launch {
            repository.updateSavingGoal(
                goal.copy(currentAmount = (goal.currentAmount + addedAmount).coerceIn(0.0, goal.targetAmount))
            )
            incrementAdAction()
        }
    }

    fun deleteSavingGoal(goal: SavingGoalEntity) {
        viewModelScope.launch {
            repository.deleteSavingGoal(goal)
        }
    }

    // Export Data in CSV format
    fun exportToCSV(context: Context) {
        try {
            val builder = StringBuilder()
            builder.append("ID,Type,Montant,Devise,Categorie,Description,Date\n")
            val list = transactions.value
            for (tx in list) {
                // Formatting date nicely
                val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                val dateStr = df.format(Date(tx.date))
                // Sanitize description or details
                val cleanDesc = tx.description.replace(",", ";").replace("\n", " ")
                builder.append("${tx.id},${tx.type},${tx.amount},${tx.currency},${tx.category},$cleanDesc,$dateStr\n")
            }

            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("MoneyFlow CSV Backup", builder.toString())
            clipboard.setPrimaryClip(clip)

            Toast.makeText(context, "Sauvegarde CSV copiée dans le presse-papiers !", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Erreur lors de l'exportation: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Export Data in JSON format
    fun exportToJSON(context: Context) {
        try {
            val builder = StringBuilder()
            builder.append("[\n")
            val list = transactions.value
            for (i in list.indices) {
                val tx = list[i]
                builder.append("  {\n")
                builder.append("    \"id\": ${tx.id},\n")
                builder.append("    \"type\": \"${tx.type}\",\n")
                builder.append("    \"amount\": ${tx.amount},\n")
                builder.append("    \"currency\": \"${tx.currency}\",\n")
                builder.append("    \"category\": \"${tx.category}\",\n")
                builder.append("    \"description\": \"${tx.description.replace("\"", "\\\"")}\",\n")
                builder.append("    \"date\": ${tx.date}\n")
                if (i < list.size - 1) {
                    builder.append("  },\n")
                } else {
                    builder.append("  }\n")
                }
            }
            builder.append("]")

            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("MoneyFlow JSON Backup", builder.toString())
            clipboard.setPrimaryClip(clip)

            Toast.makeText(context, "Sauvegarde JSON copiée dans le presse-papiers !", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Erreur lors de l'exportation: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Import Data from JSON string
    fun importFromJSON(context: Context, jsonStr: String): Boolean {
        try {
            if (jsonStr.trim().isEmpty()) {
                Toast.makeText(context, "Le contenu à importer est vide !", Toast.LENGTH_SHORT).show()
                return false
            }
            // Super simple custom regex-free-like JSON parsing for absolute crash-proof local handling
            // This reads objects matching keys: "type", "amount", "currency", "category", "description", "date"
            val transactionsToImport = mutableListOf<TransactionEntity>()

            // Simple tokens split
            val objects = jsonStr.split("},")
            for (obj in objects) {
                var type = "DEPENSE"
                var amount = 0.0
                var currency = "USD"
                var category = "Autres"
                var description = "Importé"
                var date = System.currentTimeMillis()

                val kvs = obj.split(",")
                for (kv in kvs) {
                    val pair = kv.split(":")
                    if (pair.size >= 2) {
                        val key = pair[0].replace("\"", "").replace("{", "").replace("[", "").trim()
                        val valueStr = pair.subList(1, pair.size).joinToString(":").replace("\"", "").replace("}", "").replace("]", "").trim()

                        when (key) {
                            "type" -> type = valueStr
                            "amount" -> amount = valueStr.toDoubleOrNull() ?: 0.0
                            "currency" -> currency = valueStr
                            "category" -> category = valueStr
                            "description" -> description = valueStr
                            "date" -> date = valueStr.toLongOrNull() ?: System.currentTimeMillis()
                        }
                    }
                }
                transactionsToImport.add(
                    TransactionEntity(
                        type = type,
                        amount = amount,
                        currency = currency,
                        category = category,
                        description = description,
                        date = date
                    )
                )
            }

            if (transactionsToImport.isNotEmpty()) {
                viewModelScope.launch {
                    for (tx in transactionsToImport) {
                        repository.insertTransaction(tx)
                    }
                }
                Toast.makeText(context, "${transactionsToImport.size} transactions importées avec succès !", Toast.LENGTH_SHORT).show()
                return true
            } else {
                Toast.makeText(context, "Format incorrect ou aucune transaction trouvée.", Toast.LENGTH_SHORT).show()
                return false
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Erreur lors de l'importation: ${e.message}", Toast.LENGTH_LONG).show()
            return false
        }
    }

    // Reset database
    fun resetData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }
}

data class FinancialSummary(
    val totalIncome: Double,
    val totalExpense: Double,
    val balance: Double
)
