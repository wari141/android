package com.fianlly

import android.icu.text.NumberFormat
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fianlly.ui.theme.FianllyTheme
import com.google.firebase.database.FirebaseDatabase
import java.time.LocalDate
import java.time.LocalDate.now
import java.util.Locale
import kotlin.random.Random


class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FianllyTheme() {

                val items = remember { mutableStateListOf<Item>() }
                ProfitCalculatorScreen()


            }
        }
    }
}

data class Item(
    val id: Int,
    val style: String,
    val cost: Double,


    ) {
    val employed: Double = cost * 0.4
    val finisher: Double = employed * 0.2
    val grossProfit: Double = cost - employed - finisher

}

data class Expense(
    val id: Int = Random.nextInt(), // For unique identification in lists
    val name: String,
    val cost: Double
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfitCalculatorScreen() {
    val items = remember { mutableStateListOf<Item>() }
    val expenses = remember { mutableStateListOf<Expense>() }

    var styleInput by remember { mutableStateOf("") }
    var costInput by remember { mutableStateOf("") }

    var expenseNameInput by remember { mutableStateOf("") }
    var expenseCostInput by remember { mutableStateOf("") }

    val totalGrossProfit = items.sumOf { it.grossProfit }
    val totalExpenses = expenses.sumOf { it.cost }
    val netProfit = totalGrossProfit - totalExpenses
    val database = FirebaseDatabase.getInstance()
    // Example: reference to the root, or a specific child node
    val myRef = database.getReference("path/to/your/data")


    val kenyaLocale = Locale("sw", "KE") // Swahili in Kenya, or "en", "KE" for English in Kenya

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(kenyaLocale) }
    var showSummaryDialog by remember { mutableStateOf(false) }
// State to hold the summary data (you might want a more structured class later)
    var dailySummary by remember { mutableStateOf<String?>(null) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Glowbook") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section for adding new Items (Styles)
            item {
                Text("Add New Style", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = styleInput,
                    onValueChange = { styleInput = it },
                    label = { Text("Style Name") }, // Corrected: Use a Text composable for the label
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = costInput,
                    onValueChange = { costInput = it },
                    label = { Text("Cost") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val cost = costInput.toDoubleOrNull()
                        if (styleInput.isNotBlank() && cost != null && cost > 0) {
                            val newItem = Item(id = items.size + 1, style = styleInput, cost = cost) // Consider a more robust ID generation

                            // --- Firebase Save for Item (Style) ---
                            val database = FirebaseDatabase.getInstance()
                            val stylesRef = database.getReference("dailyStyles/${LocalDate.now()}") // Example path
                            stylesRef.push().setValue(newItem)
                                .addOnSuccessListener {
                                    Log.d("Firebase", "Style saved successfully!")
                                    items.add(newItem) // Add to local list after successful save
                                }
                                .addOnFailureListener { e ->
                                    Log.w("Firebase", "Error saving style", e)
                                    // Handle error (e.g., show a Snackbar)
                                }
                            // --- End Firebase Save ---

                            styleInput = ""
                            costInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Style")
                }
            }


            // Display Added Items
            if (items.isNotEmpty()) {
                item {
                    Text("Styles Added", style = MaterialTheme.typography.headlineSmall)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
                items(items, key = { it.id }) { item ->

                    ItemCard(item, currencyFormatter)
                }
                item {

                    Text(
                        "Total Gross Profit: ${currencyFormatter.format(totalGrossProfit)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
            item {
                Text("Add Expense", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = expenseNameInput,
                    onValueChange = { expenseNameInput = it },
                    label = { Text("Expense Name (e.g., Rent)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = expenseCostInput,
                    onValueChange = { expenseCostInput = it },
                    label = { Text("Expense Cost") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val cost = expenseCostInput.toDoubleOrNull() // Use expenseCostInput
                        if (expenseNameInput.isNotBlank() && cost != null && cost > 0) {
                            val newExpense = Expense( // Create an Expense object
                                // id can be generated by Firebase or use Random.nextInt() if not using Firebase for IDs here
                                name = expenseNameInput,
                                cost = cost
                            )

                            // --- Firebase Save for Expense (Optional) ---
                            val database = FirebaseDatabase.getInstance()
                            // Example: Save expenses to a different path
                            val expensesRef = database.getReference("dailyExpenses/${now()}")
                            expensesRef.push().setValue(newExpense)
                                .addOnSuccessListener {
                                    Log.d("Firebase", "Expense saved successfully!")
                                    // Add to local list after successful save, or listen for Firebase changes
                                    expenses.add(newExpense) // Add to the local expenses list
                                }
                                .addOnFailureListener { e ->
                                    Log.w("Firebase", "Error saving expense", e)
                                    // Handle error
                                }
                            // --- End Firebase Save ---

                            // Clear expense inputs
                            expenseNameInput = ""
                            expenseCostInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Expense") // Changed button text
                }
            }

            // Display Added Expenses
            if (expenses.isNotEmpty()) {
                item { // This item block is for the "Expenses Added" title
                    Text("Expenses Added", style = MaterialTheme.typography.headlineSmall)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
                items(expenses, key = { it.id }) { expense -> // This items block iterates through expenses
                    ExpenseCard(expense, currencyFormatter)
                }
                item { // This item block is for "Total Expenses"
                    Text(
                        "Total Expenses: ${currencyFormatter.format(totalExpenses)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            // Display Net Profit
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Net Profit: ${currencyFormatter.format(netProfit)}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (netProfit >= 0) MaterialTheme.colorScheme.primary else Color.Red
                )
            }

            // Button to Show Daily Summary
            item {
                Spacer(modifier = Modifier.height(24.dp)) // Add some spacing
                Button(
                    onClick = {
                        val totalStyleCosts = items.sumOf { it.cost }
                        val summaryText = """
                            Daily Financial Summary:
                            ---------------------------
                            Total Style Costs: ${currencyFormatter.format(totalStyleCosts)}
                            Total Expenses: ${currencyFormatter.format(totalExpenses)}
                            ---------------------------
                            Net Profit: ${currencyFormatter.format(netProfit)}
                        """.trimIndent()

                        dailySummary = summaryText
                        showSummaryDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Show Daily Summary")
                }
            }
        } // Closing LazyColumn

        // AlertDialog for Daily Summary (should be outside LazyColumn but inside Scaffold's content)
        if (showSummaryDialog && dailySummary != null) {
            AlertDialog(
                onDismissRequest = {
                    showSummaryDialog = false
                    dailySummary = null
                },
                title = { Text("Daily Summary") },
                text = { Text(dailySummary!!) },
                confirmButton = {
                    TextButton(onClick = {
                        showSummaryDialog = false
                        dailySummary = null
                    }) {
                        Text("OK")
                    }
                }
            )
        }
    } // Closing Scaffold
} // Closing ProfitCalculatorScreen composable




    @Composable
    fun ItemCard(item: Item, formatter: NumberFormat) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Style: ${item.style}", style = MaterialTheme.typography.titleMedium)
                Text("Initial Cost: ${formatter.format(item.cost)}")
                Text("Employed Cost (40%): ${formatter.format(item.employed)}")
                Text("Finisher Cost (20% of Employed): ${formatter.format(item.finisher)}")
                Text(
                    "Gross Profit: ${formatter.format(item.grossProfit)}",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    @Composable
    fun ExpenseCard(expense: Expense, formatter: NumberFormat) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(expense.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    formatter.format(expense.cost),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Red
                )
            }
        }
    }


