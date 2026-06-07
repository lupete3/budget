package com.example.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.FinanceViewModel
import java.util.*

@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTheme by viewModel.theme.collectAsStateWithLifecycle()
    val defaultCur by viewModel.defaultCurrency.collectAsStateWithLifecycle()
    val rate by viewModel.exchangeRate.collectAsStateWithLifecycle()
    val isAdMobEnabled by viewModel.isAdMobEnabled.collectAsStateWithLifecycle()

    var showResetDataConfirm by remember { mutableStateOf(false) }
    var showRateConfigDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    // Result handle for Notification Permission Request
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            triggerNotification(context)
        } else {
            Toast.makeText(context, "Permission refusée : Impossible de déclencher les notifications", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- TITLE ---
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "Configurations",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Ajustez vos préférences locales et sauvegardez vos données",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- PREFERENCES SECTION ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Préférences de l'application",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 1. Currency Pick Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Devise par Défaut", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Devise principale de consolidation", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { viewModel.settingsManager.setDefaultCurrencyPreference("USD") },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (defaultCur == "USD") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text("USD", fontWeight = if (defaultCur == "USD") FontWeight.Bold else FontWeight.Normal)
                            }
                            Text("|")
                            TextButton(
                                onClick = { viewModel.settingsManager.setDefaultCurrencyPreference("CDF") },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (defaultCur == "CDF") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text("CDF", fontWeight = if (defaultCur == "CDF") FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Exchange rate configure Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRateConfigDialog = true },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Taux de Conversion", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Taux de change d'arbitrage local", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "1 USD = $rate CDF",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp
                            )
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit rate", modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. Theme Toggle Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Mode Sombre", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Affichage sombre pour réduire l'impact oculaire", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        var isDarkMode = currentTheme == "DARK"
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { checked ->
                                viewModel.settingsManager.setThemePreference(if (checked) "DARK" else "LIGHT")
                            }
                        )
                    }
                }
            }
        }

        // --- EXPORT AND IMPORT BACKUP SECTION ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Import / Export de Sécurité 🗄️",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = "MoneyFlow stocke tout localement. Sauvegardez vos données en copiant le texte chiffré dans le presse-papiers pour archivage externe.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.exportToCSV(context) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_csv_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "csv")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Partage CSV")
                        }

                        Button(
                            onClick = { viewModel.exportToJSON(context) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_json_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CloudDownload, contentDescription = "json")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export JSON")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_backup_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "import")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Importer une Sauvegarde JSON")
                    }
                }
            }
        }

        // --- ADMOB SIMULATION & LOCAL NOTIFICATION SECTION ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Intégration Publicitaire (AdMob Simulé)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.8f)) {
                            Text("Bannières & Interstitiels", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Activer mères et interstitiels simulés (AdMob intégré)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Switch(
                            checked = isAdMobEnabled,
                            onCheckedChange = { checked ->
                                viewModel.settingsManager.setAdMobEnabledPreference(checked)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Trigger Local Notification Trigger Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.7f)) {
                            Text("Tester Notifications Locales", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Déclencher une alerte d'enregistrement de dépenses locale", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        triggerNotification(context)
                                    }
                                } else {
                                    triggerNotification(context)
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = "Test Notification")
                        }
                    }
                }
            }
        }

        // --- RESET DATA SECTION ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Zone de Danger ⚠️",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = { showResetDataConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_data_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Warning")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Réinitialiser Complètement les Données")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }

    // --- CONFIG DIALOGS ---

    // 1. EXCHANGE RATE DIALOG
    if (showRateConfigDialog) {
        var inputRate by remember { mutableStateOf(rate.toString()) }

        AlertDialog(
            onDismissRequest = { showRateConfigDialog = false },
            title = { Text("Fixer le Taux de Change Actuel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Configurez le taux de conversion de référence (ex: 1 USD = 2800 CDF)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = inputRate,
                        onValueChange = { inputRate = it },
                        label = { Text("Valeur de 1 USD en CDF") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = inputRate.toDoubleOrNull()
                        if (parsed != null && parsed > 0) {
                            viewModel.settingsManager.setExchangeRatePreference(parsed)
                            showRateConfigDialog = false
                            Toast.makeText(context, "Nouveau taux de change enregistré !", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Mettre à jour")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateConfigDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // 2. CONFIRM RESET DATA
    if (showResetDataConfirm) {
        AlertDialog(
            onDismissRequest = { showResetDataConfirm = false },
            title = { Text("Supprimer toutes les données ?") },
            text = {
                Text("Cette opération chassera définivement toutes vos transactions, enveloppes budgétaires et objectifs d'épargne stockés localement. Cette action est irréversible.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetData()
                        showResetDataConfirm = false
                        Toast.makeText(context, "Toutes les données locales ont été effacées.", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Effacer tout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDataConfirm = false }) {
                    Text("Garder mes données")
                }
            }
        )
    }

    // 3. IMPORT BACKUP DIALOG
    if (showImportDialog) {
        var inputJson by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Coller une Sauvegarde JSON") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Collez le texte extrait de votre précédente exportation JSON pour restaurer l'historique.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = inputJson,
                        onValueChange = { inputJson = it },
                        label = { Text("Sauvegarde JSON") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 15
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = viewModel.importFromJSON(context, inputJson)
                        if (success) {
                            showImportDialog = false
                        }
                    }
                ) {
                    Text("Importer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

// Native Local notification trigger logic with channel registration
private fun triggerNotification(context: Context) {
    val channelId = "moneyflow_alerts"
    val channelName = "Alertes MoneyFlow"

    // Create Notification Channel (important for targetSdk 26+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(channelId, channelName, importance).apply {
            description = "Channel de rappels d'épargne MoneyFlow"
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    // Build the Notification object
    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Rappel Financier du Jour 💰")
        .setContentText("Prenez un instant pour enregistrer vos flux de trésorerie aujourd'hui. Vos enveloppes budgétaires vous en remercieront !")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    // Trigger the notification
    with(NotificationManagerCompat.from(context)) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            notify(Date().time.toInt(), builder.build())
            Toast.makeText(context, "Notification de rappel expédiée !", Toast.LENGTH_SHORT).show()
        }
    }
}
