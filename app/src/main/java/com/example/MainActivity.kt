package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FinanceViewModel
import com.example.ui.theme.FintechBlue
import com.example.ui.theme.FintechGreen
import com.example.ui.theme.FintechRed
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)[FinanceViewModel::class.java]

        setContent {
            val userTheme by viewModel.theme.collectAsStateWithLifecycle()
            val useDarkTheme = when (userTheme) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = useDarkTheme) {
                MainContainer(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(viewModel: FinanceViewModel) {
    var currentTab by remember { mutableStateOf(0) } // Tabs: 0: Dash, 1: Txs, 2: Stats, 3: Budget, 4: Settings
    var showAddTransactionDialog by remember { mutableStateOf(false) }

    val isAdMobEnabled by viewModel.isAdMobEnabled.collectAsStateWithLifecycle()
    val showInterstitialAd by viewModel.showInterstitial.collectAsStateWithLifecycle()
    val testCur by viewModel.defaultCurrency.collectAsStateWithLifecycle()
    val userTheme by viewModel.theme.collectAsStateWithLifecycle()
    val useDarkTheme = when (userTheme) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Column {
                // Simulated AdMob Banner Placement if enabled
                if (isAdMobEnabled) {
                    SimulatedAdMobBanner()
                }

                // Standard Material 3 Navigation Bar with Sophisticated Dark visual cues
                HorizontalDivider(color = if (useDarkTheme) Color(0xFF1E293B).copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant)
                NavigationBar(
                    modifier = Modifier.testTag("bottom_nav_bar").windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = if (useDarkTheme) Color(0xFF0A0C10) else MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Accueil", fontSize = 11.sp) },
                        modifier = Modifier.testTag("nav_dashboard")
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = "Transactions") },
                        label = { Text("Flux", fontSize = 11.sp) },
                        modifier = Modifier.testTag("nav_transactions")
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        icon = { Icon(imageVector = Icons.Default.PieChart, contentDescription = "Statistiques") },
                        label = { Text("Analyses", fontSize = 11.sp) },
                        modifier = Modifier.testTag("nav_stats")
                    )
                    NavigationBarItem(
                        selected = currentTab == 3,
                        onClick = { currentTab = 3 },
                        icon = { Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = "Budget") },
                        label = { Text("Budget", fontSize = 11.sp) },
                        modifier = Modifier.testTag("nav_budget")
                    )
                    NavigationBarItem(
                        selected = currentTab == 4,
                        onClick = { currentTab = 4 },
                        icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Paramètres") },
                        label = { Text("Paramètres", fontSize = 11.sp) },
                        modifier = Modifier.testTag("nav_settings")
                    )
                }
            }
        },
        floatingActionButton = {
            // Floating action button present on Home and Transaction tabs for extreme UX convenience
            if (currentTab == 0 || currentTab == 1) {
                FloatingActionButton(
                    onClick = { showAddTransactionDialog = true },
                    modifier = Modifier.testTag("add_transaction_fab").padding(bottom = 8.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Ajouter une transaction",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Animated screen swaps
            Crossfade(targetState = currentTab, label = "tab_transitions") { tabIndex ->
                when (tabIndex) {
                    0 -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToTransactions = { currentTab = 1 }
                    )
                    1 -> TransactionsScreen(viewModel = viewModel)
                    2 -> StatsScreen(viewModel = viewModel)
                    3 -> BudgetScreen(viewModel = viewModel)
                    4 -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }

    // --- DIALOG FOR CREATING A NEW TRANSACTION ---
    if (showAddTransactionDialog) {
        var type by remember { mutableStateOf("DEPENSE") } // "DEPENSE" or "REVENU"
        var amount by remember { mutableStateOf("") }
        var currency by remember { mutableStateOf(testCur) } // defaults to preference
        var category by remember { mutableStateOf("Autres") }
        var description by remember { mutableStateOf("") }

        val categoriesForSelectedType = if (type == "REVENU") {
            listOf("Salaire", "Business", "Vente", "Freelance", "Bonus", "Autres")
        } else {
            listOf("Nourriture", "Transport", "Loyer", "Santé", "Électricité", "Eau", "Téléphone", "Internet", "Famille", "Commerce", "Divertissement", "Autres")
        }

        // Set category to first valid option when type shifts
        LaunchedEffect(type) {
            category = categoriesForSelectedType.first()
        }

        AlertDialog(
            onDismissRequest = { showAddTransactionDialog = false },
            title = {
                Text(
                    text = "Enregistrer une Transaction",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Type selector buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { type = "DEPENSE" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "DEPENSE") FintechRed else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (type == "DEPENSE") Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Dépense (Sortie)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = { type = "REVENU" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "REVENU") FintechGreen else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (type == "REVENU") Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Revenu (Entrée)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    // Numeric entry
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Montant") },
                        placeholder = { Text("0.00") },
                        modifier = Modifier.fillMaxWidth().testTag("add_amount_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Currency toggle picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Devise :", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (currency == "USD"),
                                onClick = { currency = "USD" }
                            )
                            Text("USD ($)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (currency == "CDF"),
                                onClick = { currency = "CDF" }
                            )
                            Text("CDF (FC)")
                        }
                    }

                    // Description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description / Bénéficiaire") },
                        placeholder = { Text("Achat pain, Facture SNEL, Vente boutique...") },
                        modifier = Modifier.fillMaxWidth().testTag("add_desc_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Category dropdown popup select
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
                            categoriesForSelectedType.forEach { option ->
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
                        val parsedVal = amount.toDoubleOrNull()
                        if (parsedVal != null && parsedVal > 0) {
                            viewModel.addTransaction(
                                type = type,
                                amount = parsedVal,
                                currency = currency,
                                category = category,
                                description = description.ifEmpty { category }
                            )
                            showAddTransactionDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_transaction_button")
                ) {
                    Text("Confirmer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTransactionDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // --- SIMULATED INTERSTITIAL AD OVERLAY ---
    if (showInterstitialAd) {
        SimulatedInterstitialAd(
            onDismiss = { viewModel.dismissInterstitial() }
        )
    }
}

// Simulated high fidelity local banner advertisement placeholder
@Composable
fun SimulatedAdMobBanner() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(0.dp)),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        val sponsors = listOf(
            "Financement Express • Boostez votre commerce local d'épicerie en 2h à taux préférentiel !",
            "MoneyFlow Premium • Passez au niveau supérieur : 0% de publicité et statistiques à vie !",
            "Taux de Change • Convertissez vos Francs Congolais ou Dollars au taux d'arbitrage sécurisé !",
            "Épargne Solidaire • Fixez vos enveloppes et gagnez des bonus de fidélité mensuels."
        )
        // Rotate sponsor messages periodically based on current minute
        val activeSponsor = remember {
            val cal = Calendar.getInstance()
            sponsors[cal.get(Calendar.MINUTE) % sponsors.size]
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFF39C12), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Ad",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = activeSponsor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Ad Info",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

// Simulated Fullscreen Interstitial Ad Composable popup
@Composable
fun SimulatedInterstitialAd(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .clickable { /* Block clicks underlying */ },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE74C3C), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "PUBLICITÉ PARTENAIRE",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { onDismiss() },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = "Sponsor Logo",
                tint = FintechGreen,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Offre Spéciale MoneyFlow Premium",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Soutenez le développement offline et débloquez la synchronisation instantanée du taux journalier interbancaire.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onDismiss() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = FintechGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Passer l'Annonce", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
