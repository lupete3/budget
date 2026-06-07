package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.FintechBlue
import com.example.ui.theme.FintechGreen
import com.example.ui.theme.FintechRed
import com.example.ui.viewmodel.FinanceViewModel
import java.util.*

@Composable
fun StatsScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val testCur by viewModel.defaultCurrency.collectAsStateWithLifecycle()

    val expenses = transactions.filter { it.type == "DEPENSE" }
    val incomes = transactions.filter { it.type == "REVENU" }

    // Group expenses by category
    val expensesByCategory = remember(expenses, testCur) {
        expenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { viewModel.convertValue(it.amount, it.currency, testCur) } }
            .toList()
            .sortedByDescending { it.second }
    }

    val totalExpenses = remember(expensesByCategory) { expensesByCategory.sumOf { it.second } }

    // Predefined colors for categories in pie/donut chart
    val sliceColors = listOf(
        Color(0xFF0052FF), // Royal Blue
        Color(0xFF34C759), // Green
        Color(0xFFFF9500), // Orange
        Color(0xFFFF3B30), // Red
        Color(0xFFAF52DE), // Purple
        Color(0xFF5AC8FA), // Light Blue
        Color(0xFFFFCC00), // Yellow
        Color(0xFF4CD964), // Mint Green
        Color(0xFFFF2D55), // Hot Pink
        Color(0xFF8E8E93), // Gray
        Color(0xFF5856D6), // Indigo
        Color(0xFFD1D1D6)  // Light Gray
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER ---
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "Analyses Visuelles",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Vos habitudes financières d'un seul coup d'œil",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Pas d'analyses",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Données insuffisantes",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Ajoutez des revenus et dépenses pour générer des graphiques.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp)
                        )
                    }
                }
            }
        } else {
            // --- COMPARATIVE INCOME VS EXPENSE BLOCK ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stats_income_vs_expense"),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShowChart,
                                contentDescription = "Revenus vs Dépenses",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Mise en Balance : Entrées vs Sorties",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        val summary = viewModel.getFinancialSummary(testCur)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Drawn Side-by-Side Comparison Columns
                        ColumnComparisons(
                            income = summary.totalIncome,
                            expense = summary.totalExpense,
                            formattedIncome = viewModel.formatCurrency(summary.totalIncome, testCur),
                            formattedExpense = viewModel.formatCurrency(summary.totalExpense, testCur)
                        )
                    }
                }
            }

            // --- EXPENSES BY CATEGORY DONUT CHART ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = "Dépenses par catégorie",
                                tint = FintechRed
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Dépenses par Catégorie",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        if (expensesByCategory.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Aucune dépense enregistrée.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            var hoveredIndex by remember { mutableStateOf(-1) }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Canvas Donut Chart Component
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                DonutChart(
                                    categoryValues = expensesByCategory,
                                    total = totalExpenses,
                                    colors = sliceColors,
                                    modifier = Modifier.size(170.dp)
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Total Sorties",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = viewModel.formatCurrency(totalExpenses, testCur),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Explanatory Category distribution legend rows
                            expensesByCategory.forEachIndexed { index, pair ->
                                val categoryName = pair.first
                                val categoryValue = pair.second
                                val pct = if (totalExpenses > 0) (categoryValue / totalExpenses) * 100 else 0.0
                                val color = sliceColors[index % sliceColors.size]

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(color, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = categoryName,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = "${viewModel.formatCurrency(categoryValue, testCur)} (${pct.toInt()}%)",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

// Side-by-side Comparative Column chart custom canvas
@Composable
fun ColumnComparisons(
    income: Double,
    expense: Double,
    formattedIncome: String,
    formattedExpense: String
) {
    val maximum = maxOf(income, expense, 1.0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            // Income bar
            val incomeProgress = (income / maximum).toFloat().coerceIn(0.01f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = formattedIncome,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FintechGreen
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight(incomeProgress)
                        .background(FintechGreen, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                )
            }

            // Expense bar
            val expenseProgress = (expense / maximum).toFloat().coerceIn(0.01f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = formattedExpense,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FintechRed
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight(expenseProgress)
                        .background(FintechRed, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = "Entrées (Revenus)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = FintechGreen,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sorties (Dépenses)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = FintechRed,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Custom Drawn Interactive Donut Chart using Canvas API
@Composable
fun DonutChart(
    categoryValues: List<Pair<String, Double>>,
    total: Double,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    if (total <= 0.0) return

    Canvas(modifier = modifier) {
        val strokeWidth = 24.dp.toPx()
        val sizeOffset = strokeWidth
        val chartSize = Size(size.width - sizeOffset, size.height - sizeOffset)
        val topLeftOffset = Offset(sizeOffset / 2, sizeOffset / 2)

        var startAngle = -90f

        categoryValues.forEachIndexed { idx, pair ->
            val sweepAngle = ((pair.second / total) * 360f).toFloat()
            val color = colors[idx % colors.size]

            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeftOffset,
                size = chartSize,
                style = Stroke(width = strokeWidth)
            )

            startAngle += sweepAngle
        }
    }
}
