package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.model.BudgetEntity
import com.example.ui.theme.FintechGreen
import com.example.ui.theme.FintechRed
import com.example.ui.viewmodel.FinanceViewModel
import java.util.*

@Composable
fun BudgetScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val testCur by viewModel.defaultCurrency.collectAsStateWithLifecycle()

    var showAddBudgetDialog by remember { mutableStateOf(false) }

    val categories = listOf(
        "Nourriture", "Transport", "Loyer", "Santé", "Électricité", "Eau", 
        "Téléphone", "Internet", "Famille", "Commerce", "Divertissement", "Autres"
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- TITLE ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enveloppes Budgétaires",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Planifiez vos dépenses par catégorie pour ce mois",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { showAddBudgetDialog = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Budget")
                    }
                }
            }

        // --- EMPTY STATE ---
        if (budgets.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = "Aucun budget",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Aucun budget planifié ce mois",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Créez un budget mensuel (ex: Nourriture: 150$) pour surveiller vos flux et éviter le dépassement.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { showAddBudgetDialog = true }) {
                            Text("Créer mon premier budget")
                        }
                    }
                }
            }
        } else {
            // --- EXPENDITURE METRIC LISTS ---
            items(budgets, key = { it.category }) { budget ->
                val limitAmountInDefault = viewModel.convertValue(budget.limitAmount, budget.currency, testCur)
                val currentSpentInDefault = viewModel.getCategoryExpenditure(budget.category, testCur)
                val remainingFund = limitAmountInDefault - currentSpentInDefault
                val isExceeded = currentSpentInDefault > limitAmountInDefault
                val progress = if (limitAmountInDefault > 0) (currentSpentInDefault / limitAmountInDefault).toFloat().coerceIn(0f, 1.1f) else 0f

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_item_${budget.category.lowercase()}"),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(budget.category),
                                        contentDescription = budget.category,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = budget.category,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Limite : ${viewModel.formatCurrency(limitAmountInDefault, testCur)} / mois",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(onClick = { viewModel.deleteBudget(budget.category) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Budget",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Progress representation
                        val indicatorColor = if (isExceeded) FintechRed else if (progress > 0.85f) Color(0xFFFF9500) else FintechGreen
                        LinearProgressIndicator(
                            progress = progress.coerceIn(0f, 1f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = indicatorColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dépensé : ${viewModel.formatCurrency(currentSpentInDefault, testCur)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isExceeded) FintechRed else MaterialTheme.colorScheme.onBackground
                            )

                            Text(
                                text = "${(progress * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = indicatorColor
                            )
                        }

                        // Overflow Alert message block
                        if (isExceeded) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = FintechRed.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Alert",
                                        tint = FintechRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Alerte : Dépassement de ${viewModel.formatCurrency(-remainingFund, testCur)} !",
                                        color = FintechRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else if (progress > 0.85f) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFF9500).copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Avertissement",
                                        tint = Color(0xFFFF9500),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Attention : Seuil de 85% atteint ! Reste : ${viewModel.formatCurrency(remainingFund, testCur)}",
                                        color = Color(0xFFFF9500),
                                        fontSize = 12.sp,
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
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    FloatingActionButton(
        onClick = { showAddBudgetDialog = true },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(bottom = 16.dp, end = 16.dp)
            .testTag("add_budget_fab"),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White,
        shape = androidx.compose.foundation.shape.CircleShape
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Ajouter un budget",
            modifier = Modifier.size(28.dp)
        )
    }
}

    // --- ADD DIALOG FOR BUDGET CREATION ---
    if (showAddBudgetDialog) {
        var selectedCategory by remember { mutableStateOf(categories.first()) }
        var limitAmount by remember { mutableStateOf("") }
        var currency by remember { mutableStateOf(testCur) } // matches preferred default

        AlertDialog(
            onDismissRequest = { showAddBudgetDialog = false },
            title = { Text("Fixer une Limite de Budget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Category choose
                    var dropExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Sélectionner la Catégorie : $selectedCategory")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                        }

                        DropdownMenu(
                            expanded = dropExpanded,
                            onDismissRequest = { dropExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        selectedCategory = cat
                                        dropExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Limit input field
                    OutlinedTextField(
                        value = limitAmount,
                        onValueChange = { limitAmount = it },
                        label = { Text("Limite mensuelle") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Currency picker Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Devise :", fontWeight = FontWeight.Bold)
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
                        val limit = limitAmount.toDoubleOrNull()
                        if (limit != null && limit > 0) {
                            viewModel.setBudget(selectedCategory, limit, currency)
                            showAddBudgetDialog = false
                        }
                    }
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBudgetDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
