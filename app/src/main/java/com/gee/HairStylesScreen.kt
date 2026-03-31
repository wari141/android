package com.gee

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

@Composable
fun Finisher(){

}

data class MismatchRecord(
    val day: String = "",
    val date: String = "",
    val time: String = "",
    val workerStyle: String = "",
    val secretaryStyle: String = "",
    val workerEarning: Double = 0.0,
    val secretaryEarning: Double = 0.0,
    val message: String = ""
)

data class JobRecord(
    val hairstyleId: String = "",
    val styleName: String = "",
    val earning: Double = 0.0,
    val exactDate: String = "",
    val exactTime: String = "",
    val exactDayName: String = ""
)

data class WorkerItem(
    val uid: String = "",
    val name: String = "",
    val email: String = ""
)

@Composable
fun WorkersAvailableScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()
    var workers by remember { mutableStateOf(listOf<WorkerItem>()) }

    LaunchedEffect(Unit) {
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                val list = mutableListOf<WorkerItem>()

                for (doc in result) {
                    val role = doc.getString("role") ?: ""

                    if (role.lowercase() == "worker") {
                        val name = (doc.getString("firstname") ?: "") + " " +
                                (doc.getString("surname") ?: "")
                        val email = doc.getString("email") ?: ""

                        list.add(
                            WorkerItem(
                                uid = doc.id,
                                name = name,
                                email = email
                            )
                        )
                    }
                }

                workers = list
            }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Workers Available", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(workers) { worker ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            navController.navigate("worker_payment/${worker.uid}")
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(worker.name)
                        Text(worker.email)
                    }
                }
            }
        }
    }
}

@Composable
fun WorkerPaymentScreen(workerUid: String, navController: NavController) {

    val db = FirebaseFirestore.getInstance()

    var workerName by remember { mutableStateOf("") }
    var workerEmail by remember { mutableStateOf("") }

    val mismatches = remember { mutableStateListOf<MismatchRecord>() }
    var totalAmount by remember { mutableDoubleStateOf(0.0) }
    var checked by remember { mutableStateOf(false) }
    var recordsMatch by remember { mutableStateOf(false) }

    fun checkMonthlyPayment() {

        val workerJobs = mutableListOf<JobRecord>()
        val secretaryJobs = mutableListOf<JobRecord>()

        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)

        db.collection("users").document(workerUid).get()
            .addOnSuccessListener { user ->

                workerName = (user.getString("firstname") ?: "") + " " +
                        (user.getString("surname") ?: "")
                workerEmail = user.getString("email") ?: ""

                db.collection("worker_jobs")
                    .whereEqualTo("workerUid", workerUid)
                    .get()
                    .addOnSuccessListener { workerResult ->

                        for (doc in workerResult) {
                            val m = doc.getLong("exactMonth")?.toInt()
                            val y = doc.getLong("exactYear")?.toInt()

                            if (m == month && y == year) {
                                workerJobs.add(
                                    JobRecord(
                                        hairstyleId = doc.getString("hairstyleId") ?: "",
                                        styleName = doc.getString("styleName") ?: "",
                                        earning = doc.getDouble("earning") ?: 0.0,
                                        exactDate = doc.getString("exactDate") ?: "",
                                        exactTime = doc.getString("exactTime") ?: "",
                                        exactDayName = doc.getString("exactDayName") ?: ""
                                    )
                                )
                            }
                        }

                        db.collection("secretary_jobs")
                            .whereEqualTo("workerUid", workerUid)
                            .get()
                            .addOnSuccessListener { secResult ->

                                for (doc in secResult) {
                                    val m = doc.getLong("exactMonth")?.toInt()
                                    val y = doc.getLong("exactYear")?.toInt()

                                    if (m == month && y == year) {
                                        secretaryJobs.add(
                                            JobRecord(
                                                hairstyleId = doc.getString("hairstyleId") ?: "",
                                                styleName = doc.getString("styleName") ?: "",
                                                earning = doc.getDouble("earning") ?: 0.0,
                                                exactDate = doc.getString("exactDate") ?: "",
                                                exactTime = doc.getString("exactTime") ?: "",
                                                exactDayName = doc.getString("exactDayName") ?: ""
                                            )
                                        )
                                    }
                                }

                                mismatches.clear()
                                totalAmount = 0.0

                                val used = mutableSetOf<Int>()

                                for (w in workerJobs) {

                                    val index = secretaryJobs.withIndex().indexOfFirst { (i, s) ->
                                        i !in used &&
                                                s.hairstyleId == w.hairstyleId &&
                                                s.exactDate == w.exactDate &&
                                                s.earning == w.earning
                                    }

                                    if (index != -1) {
                                        used.add(index)
                                        totalAmount += w.earning
                                    } else {
                                        val possible = secretaryJobs.firstOrNull {
                                            it.exactDate == w.exactDate
                                        }

                                        mismatches.add(
                                            MismatchRecord(
                                                day = w.exactDayName,
                                                date = w.exactDate,
                                                time = w.exactTime,
                                                workerStyle = w.styleName,
                                                secretaryStyle = possible?.styleName ?: "No record",
                                                workerEarning = w.earning,
                                                secretaryEarning = possible?.earning ?: 0.0,
                                                message = "Mismatch"
                                            )
                                        )
                                    }
                                }

                                recordsMatch = mismatches.isEmpty()
                                checked = true
                            }
                    }
            }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Worker Payment", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(10.dp))

        Text("Name: $workerName")
        Text("Email: $workerEmail")

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { checkMonthlyPayment() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Amount To Be Paid This Month")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (checked && recordsMatch) {
            Text("Total Amount: $totalAmount")
        }

        if (checked && !recordsMatch) {
            Text("Error: Records do not match")

            LazyColumn {
                items(mismatches) { mismatch ->
                    Text("${mismatch.day} ${mismatch.date} ${mismatch.time}")
                    Text("Worker: ${mismatch.workerStyle} - ${mismatch.workerEarning}")
                    Text("Secretary: ${mismatch.secretaryStyle} - ${mismatch.secretaryEarning}")
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

data class HairstyleData(
    val id: String = "",
    val styleName: String = "",
    val totalCost: Double = 0.0,
    val labour: Double = 0.0,
    val commission: Double = 0.0,
    val finisher: Double = 0.0,
    val grossProfit: Double = 0.0
)

@Composable
fun HairstyleScreen() {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var styleName by remember { mutableStateOf("") }
    var totalCost by remember { mutableStateOf("") }
    var labour by remember { mutableStateOf("") }
    var commission by remember { mutableStateOf("") }
    var finisher by remember { mutableStateOf("") }

    var isEditing by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf("") }

    val hairstyleList = remember { mutableStateListOf<HairstyleData>() }

    fun clearFields() {
        styleName = ""
        totalCost = ""
        labour = ""
        commission = ""
        finisher = ""
        isEditing = false
        editingId = ""
    }

    fun loadHairstyles() {
        db.collection("hairstyles")
            .get()
            .addOnSuccessListener { result ->
                hairstyleList.clear()

                for (doc in result) {
                    hairstyleList.add(
                        HairstyleData(
                            id = doc.id,
                            styleName = doc.getString("styleName") ?: "",
                            totalCost = doc.getDouble("totalCost") ?: 0.0,
                            labour = doc.getDouble("labour") ?: 0.0,
                            commission = doc.getDouble("commission") ?: 0.0,
                            finisher = doc.getDouble("finisher") ?: 0.0,
                            grossProfit = doc.getDouble("grossProfit") ?: 0.0
                        )
                    )
                }
            }
    }

    LaunchedEffect(Unit) {
        loadHairstyles()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = if (isEditing) "Update Hairstyle" else "Add Hairstyle",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = styleName,
            onValueChange = { styleName = it },
            label = { Text("Hairstyle Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = totalCost,
            onValueChange = { totalCost = it },
            label = { Text("Total Cost") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = labour,
            onValueChange = { labour = it },
            label = { Text("Labour") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = commission,
            onValueChange = { commission = it },
            label = { Text("Commission") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = finisher,
            onValueChange = { finisher = it },
            label = { Text("Finisher (Optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        val totalCostValue = totalCost.toDoubleOrNull() ?: 0.0
        val labourValue = labour.toDoubleOrNull() ?: 0.0
        val commissionValue = commission.toDoubleOrNull() ?: 0.0
        val finisherValue = finisher.toDoubleOrNull() ?: 0.0
        val grossProfit = totalCostValue - labourValue - commissionValue - finisherValue

        Text(
            text = "Gross Profit: $grossProfit",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (styleName.isBlank()) {
                    Toast.makeText(context, "Enter hairstyle name", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val hairstyle = hashMapOf(
                    "styleName" to styleName,
                    "totalCost" to totalCostValue,
                    "labour" to labourValue,
                    "commission" to commissionValue,
                    "finisher" to finisherValue,
                    "grossProfit" to grossProfit
                )

                if (isEditing) {
                    db.collection("hairstyles")
                        .document(editingId)
                        .set(hairstyle)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Hairstyle updated successfully", Toast.LENGTH_SHORT).show()
                            clearFields()
                            loadHairstyles()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Failed to update hairstyle", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    db.collection("hairstyles")
                        .add(hairstyle)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Hairstyle added successfully", Toast.LENGTH_SHORT).show()
                            clearFields()
                            loadHairstyles()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Failed to add hairstyle", Toast.LENGTH_SHORT).show()
                        }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isEditing) "Update Hairstyle" else "Save Hairstyle")
        }

        if (isEditing) {
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { clearFields() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel Edit")
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Saved Hairstyles",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(hairstyleList) { hair ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            styleName = hair.styleName
                            totalCost = hair.totalCost.toString()
                            labour = hair.labour.toString()
                            commission = hair.commission.toString()
                            finisher = hair.finisher.toString()

                            editingId = hair.id
                            isEditing = true
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Style: ${hair.styleName}")
                        Text("Total Cost: ${hair.totalCost}")
                        Text("Labour: ${hair.labour}")
                        Text("Commission: ${hair.commission}")
                        Text("Finisher: ${hair.finisher}")
                        Text("Gross Profit: ${hair.grossProfit}")

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Tap to Edit",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}