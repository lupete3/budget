package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.model.TransactionEntity
import com.example.ui.theme.FintechBlue
import com.example.ui.theme.FintechGreen
import com.example.ui.theme.FintechRed
import com.example.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionsScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val testCur by viewModel.defaultCurrency.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("TOUS") } // "TOUS", "REVENU", "DEPENSE"
    var selectedCategoryFilter by remember { mutableStateOf("TOUTES") }

    var selectedTransactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    var selectedTransactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    // Aggregate category options based on all existing or predefined categories
    val categoryList = listOf("TOUTES") + listOf(
        "Nourriture", "Transport", "Loyer", "Santé", "Électricité", "Eau", 
        "Téléphone", "Internet", "Famille", "Commerce", "Divertissement", 
        "Salaire", "Business", "Vente", "Freelance", "Bonus", "Autres"
    )

    // Filtered transaction computation
    val filteredTransactions = remember(transactions, searchQuery, selectedTypeFilter, selectedCategoryFilter) {
        transactions.filter { tx ->
            val matchesQuery = tx.description.lowercase().contains(searchQuery.lowercase()) ||
                               tx.category.lowercase().contains(searchQuery.lowercase())
            val matchesType = selectedTypeFilter == "TOUS" || tx.type == selectedTypeFilter
            val matchesCat = selectedCategoryFilter == "TOUTES" || tx.category == selectedCategoryFilter
            matchesQuery && matchesType && matchesCat
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- TITLE HEADER ---
        Column(modifier = Modifier.padding(top = 8.dp)) {
            Text(
                text = "Flux de Trésorerie",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Recherchez, filtrez et gérez vos flux historiques",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- SEARCH BAR ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Rechercher par description, catégorie...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_bar"),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors()
        )

        // --- FILTERS ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf("TOUS", "REVENU", "DEPENSE")
            filters.forEach { filter ->
                val isSelected = selectedTypeFilter == filter
                val label = when (filter) {
                    "REVENU" -> "Entrées"
                    "DEPENSE" -> "Sorties"
                    else -> "Tous"
                }

                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTypeFilter = filter },
                    label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(50.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (filter == "REVENU") FintechGreen.copy(alpha = 0.2f)
                                                 else if (filter == "DEPENSE") FintechRed.copy(alpha = 0.2f)
                                                 else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        selectedLabelColor = if (filter == "REVENU") FintechGreen
                                             else if (filter == "DEPENSE") FintechRed
                                             else MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // --- CATEGORIES DROP FILTER BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Catégorie :",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            var expanded by remember { mutableStateOf(false) }
            Box {
                Button(
                    onClick = { expanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = selectedCategoryFilter,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categoryList.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                selectedCategoryFilter = category
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        // --- TRANSACTIONS LIST CONTAINER ---
        if (filteredTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Wallet,
                        contentDescription = "No transactions",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aucune transaction enregistrée",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ajustez vos filtres de recherche ou cliquez sur le bouton + pour en ajouter une.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("transactions_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        financeViewModel = viewModel,
                        defaultCurrency = testCur,
                        onClick = { selectedTransactionToEdit = tx },
                        onDeleteClick = { selectedTransactionToDelete = tx }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    // --- DIALOGS FOR EDIT & DELETE OPERATIONS ---

    // EDIT TRANSACTION DIALOG
    if (selectedTransactionToEdit != null) {
        val tx = selectedTransactionToEdit!!
        var type by remember { mutableStateOf(tx.type) }
        var amount by remember { mutableStateOf(tx.amount.toString()) }
        var currency by remember { mutableStateOf(tx.currency) }
        var category by remember { mutableStateOf(tx.category) }
        var description by remember { mutableStateOf(tx.description) }

        val categoryOptions = if (type == "REVENU") {
            listOf("Salaire", "Business", "Vente", "Freelance", "Bonus", "Autres")
        } else {
            listOf("Nourriture", "Transport", "Loyer", "Santé", "Électricité", "Eau", "Téléphone", "Internet", "Famille", "Commerce", "Divertissement", "Autres")
        }

        AlertDialog(
            onDismissRequest = { selectedTransactionToEdit = null },
            title = { Text("Modifier la Transaction") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Type selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { 
                                type = "DEPENSE"
                                if (category !in listOf("Autres") && category !in listOf("Nourriture", "Transport", "Loyer", "Santé", "Électricité", "Eau", "Téléphone", "Internet", "Famille", "Commerce", "Divertissement")) {
                                    category = "Autres"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "DEPENSE") FintechRed else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (type == "DEPENSE") Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Dépense", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { 
                                type = "REVENU" 
                                if (category !in listOf("Autres") && category !in listOf("Salaire", "Business", "Vente", "Freelance", "Bonus")) {
                                    category = "Autres"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "REVENU") FintechGreen else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (type == "REVENU") Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Revenu", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Amount Textfield
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Montant") },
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

                    // Description textfield
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description / Bénéficiaire") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Category dropdown select
                    var dropExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Catégorie : $category")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "dropdown")
                        }

                        DropdownMenu(
                            expanded = dropExpanded,
                            onDismissRequest = { dropExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            categoryOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        category = option
                                        dropExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedAmount = amount.toDoubleOrNull()
                        if (parsedAmount != null && parsedAmount > 0) {
                            viewModel.updateTransaction(
                                id = tx.id,
                                type = type,
                                amount = parsedAmount,
                                currency = currency,
                                category = category,
                                description = description,
                                date = tx.date
                            )
                            selectedTransactionToEdit = null
                        }
                    }
                ) {
                    Text("Mettre à jour")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTransactionToEdit = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    // CONFIRM DELETE DIALOG
    if (selectedTransactionToDelete != null) {
        val tx = selectedTransactionToDelete!!
        AlertDialog(
            onDismissRequest = { selectedTransactionToDelete = null },
            title = { Text("Supprimer la transaction ?") },
            text = {
                Text("Voulez-vous vraiment supprimer la transaction '${tx.description}' de ${viewModel.formatCurrency(tx.amount, tx.currency)} ?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(tx)
                        selectedTransactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTransactionToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

// Single Custom styled Transaction Element Composable
@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    financeViewModel: FinanceViewModel,
    defaultCurrency: String,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateString = remember(transaction.date) {
        val df = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        df.format(Date(transaction.date))
    }

    val categoryColor = remember(transaction.type) {
        if (transaction.type == "REVENU") FintechGreen else FintechRed
    }

    val categoryIcon = getCategoryIcon(transaction.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High-Contrast Circle for category icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(categoryColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = transaction.category,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Transaction Detail & Date
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description.ifEmpty { transaction.category },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${transaction.category} • $dateString",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Price tag area in explicit type coloring
            val displayAmount = if (transaction.type == "REVENU") {
                "+" + financeViewModel.formatCurrency(transaction.amount, transaction.currency)
            } else {
                "-" + financeViewModel.formatCurrency(transaction.amount, transaction.currency)
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = displayAmount,
                    color = categoryColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Right
                )

                // Show dynamic conversion value if default currency doesn't match transaction currency
                if (transaction.currency != defaultCurrency) {
                    val alternateVal = financeViewModel.convertValue(transaction.amount, transaction.currency, defaultCurrency)
                    Text(
                        text = "≈ " + financeViewModel.formatCurrency(alternateVal, defaultCurrency),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Clickable Quick-Delete Icon
            IconButton(
                onClick = { onDeleteClick() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// Category Icon Allocator
fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        "Nourriture" -> Icons.Default.Restaurant
        "Transport" -> Icons.Default.DirectionsCar
        "Loyer" -> Icons.Default.Home
        "Santé" -> Icons.Default.LocalHospital
        "Électricité" -> Icons.Default.FlashOn
        "Eau" -> Icons.Default.WaterDrop
        "Téléphone" -> Icons.Default.PhoneAndroid
        "Internet" -> Icons.Default.Wifi
        "Famille" -> Icons.Default.People
        "Commerce" -> Icons.Default.Store
        "Divertissement" -> Icons.Default.SportsEsports
        "Salaire" -> Icons.Default.Payments
        "Business" -> Icons.Default.Work
        "Vente" -> Icons.Default.ReceiptLong
        "Freelance" -> Icons.Default.Computer
        "Bonus" -> Icons.Default.Redeem
        else -> Icons.Default.ShoppingBag
    }
}
