package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.model.SavingGoalEntity
import com.example.ui.theme.FintechBlue
import com.example.ui.theme.FintechGreen
import com.example.ui.theme.FintechRed
import com.example.ui.viewmodel.FinanceViewModel
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    onNavigateToTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val testCur by viewModel.defaultCurrency.collectAsStateWithLifecycle()
    val rate by viewModel.exchangeRate.collectAsStateWithLifecycle()
    val savings by viewModel.savingGoals.collectAsStateWithLifecycle()

    val summary = viewModel.getFinancialSummary(testCur)
    val weeklyDelta = viewModel.getWeeklyExpenseTrend(testCur)
    val insights = viewModel.getFintechInsights(testCur)

    var showAddGoalDialog by remember { mutableStateOf(false) }
    var selectedGoalForContribution by remember { mutableStateOf<SavingGoalEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Minimal Fintech Modern Wallet Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tableau de Bord",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "MoneyFlow • Offline et Sécurisé",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        val message = "Taux actuel: 1 USD = $rate CDF. Modifiable dans les Paramètres."
                        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info Taux",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // --- HERO GLASSMORPHIC CARD ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("balance_card"),
                shape = RoundedCornerShape(32.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1E293B),
                                    Color(0xFF0F172A)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SOLDE DE CONVERGENCE",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = testCur,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = viewModel.formatCurrency(summary.balance, testCur),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    // Alternate Currency converter view (if default is USD, show CDF too!)
                    val otherCurrency = if (testCur == "USD") "CDF" else "USD"
                    val otherBalance = viewModel.convertValue(summary.balance, testCur, otherCurrency)
                    Text(
                        text = "≈ " + viewModel.formatCurrency(otherBalance, otherCurrency),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = "Revenus",
                                    tint = FintechGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Revenus",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = viewModel.formatCurrency(summary.totalIncome, testCur),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = "Dépenses",
                                    tint = FintechRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Dépenses",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = viewModel.formatCurrency(summary.totalExpense, testCur),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Sparkline: Last 7 days trend
                    val sparkData = viewModel.getLast7DaysExpenses(testCur)
                    if (sparkData.any { it > 0 }) {
                        Text(
                            text = "Tendance des dépenses (7 jours)",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SparklineChart(
                            points = sparkData,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Weekly percentage label
                    val trendColor = if (weeklyDelta > 0) FintechRed else FintechGreen
                    val trendText = if (weeklyDelta > 0) {
                        "Vos dépenses ont augmenté de $weeklyDelta% cette semaine."
                    } else if (weeklyDelta < 0) {
                        "Vos dépenses ont diminué de ${-weeklyDelta}% cette semaine."
                    } else {
                        "Vos dépenses hebdomadaires sont stables."
                    }
                    Text(
                        text = trendText,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // --- RAPID METRIC METADATA GRIDS ---
        item {
            Column {
                Text(
                    text = "Aussi ce mois",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val avgDaily = viewModel.getAverageDailySpendInCurrentMonth(testCur)
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Dépense Moyenne",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Moyenne/Jour", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = viewModel.formatCurrency(avgDaily, testCur),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Objectifs Épargne",
                                tint = FintechGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Cibles Épargne", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${savings.size} actifs",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // --- AUTOMATED FINTECH INSIGHTS PANEL ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Conseils et Statistiques",
                            tint = FintechGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Analyses de MoneyFlow",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    insights.forEachIndexed { idx, ins ->
                        Text(
                            text = "• $ins",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // --- SAVINGS GOALS (BONUS FEATURE) ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Objectifs d'Épargne 🎯",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { showAddGoalDialog = true }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Créer objectif")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nouveau")
                }
            }
        }

        if (savings.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Aucun objectif d'épargne en cours",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Définissez un objectif (ex: acheter un téléphone) pour épargner.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(savings) { goal ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedGoalForContribution = goal },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Objectif: ${viewModel.formatCurrency(goal.targetAmount, goal.currency)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.deleteSavingGoal(goal) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Supprimer",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val progress = (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = FintechGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Épargné: ${viewModel.formatCurrency(goal.currentAmount, goal.currency)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = FintechGreen
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }

    // --- ADD GOAL DIALOG ---
    if (showAddGoalDialog) {
        var title by remember { mutableStateOf("") }
        var targetAmount by remember { mutableStateOf("") }
        var currency by remember { mutableStateOf(testCur) } // Default to current preference

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("Nouvel Objectif d'Épargne") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nom de l'objectif (ex: Téléphone)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = targetAmount,
                        onValueChange = { targetAmount = it },
                        label = { Text("Montant cible") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Currency picker Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Devise cible :", fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (currency == "USD"),
                                onClick = { currency = "USD" }
                            )
                            Text("USD")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (currency == "CDF"),
                                onClick = { currency = "CDF" }
                            )
                            Text("CDF")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = targetAmount.toDoubleOrNull()
                        if (title.isNotEmpty() && amount != null && amount > 0) {
                            viewModel.addSavingGoal(title, amount, 0.0, currency)
                            showAddGoalDialog = false
                        }
                    }
                ) {
                    Text("Ajouter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // --- CONTRIBUTE SAVINGS DIALOG ---
    if (selectedGoalForContribution != null) {
        val goal = selectedGoalForContribution!!
        var contributionAmount by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedGoalForContribution = null },
            title = { Text("Épargner pour: ${goal.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Cible : ${viewModel.formatCurrency(goal.targetAmount, goal.currency)} • Actuel : ${viewModel.formatCurrency(goal.currentAmount, goal.currency)}",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = contributionAmount,
                        onValueChange = { contributionAmount = it },
                        label = { Text("Montant à ajouter (${goal.currency})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = contributionAmount.toDoubleOrNull()
                        if (amt != null) {
                            viewModel.updateSavingProgress(goal, amt)
                            selectedGoalForContribution = null
                        }
                    }
                ) {
                    Text("Confirmer l'épargne")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedGoalForContribution = null }) {
                    Text("Fermer")
                }
            }
        )
    }
}

// Custom Jetpack Compose Drawing Canvas helper for dynamic sparkline trends
@Composable
fun SparklineChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val maxPoint = points.maxOrNull() ?: 1.0f
        val minPoint = points.minOrNull() ?: 0.0f
        val range = if (maxPoint == minPoint) 1.0f else (maxPoint - minPoint)

        val widthStep = size.width / (points.size - 1)
        val path = Path()

        for (i in points.indices) {
            val progressY = (points[i] - minPoint) / range
            val x = i * widthStep
            val y = size.height - (progressY * size.height)

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
