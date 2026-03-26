package com.gee

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AdminScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Admin Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                navController.navigate("hairstyles")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hair Styles")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                navController.navigate("accounts")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Accounts")
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                navController.navigate("workers_available")
            }, modifier = Modifier.fillMaxWidth()
        ) {
            Text("Workers available")

        }
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                navController.navigate("settings")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Salon Settings")
        }
    }
}

@Composable
fun AccountsScreen() {

    val db = FirebaseFirestore.getInstance()
    val usersList = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->

                usersList.clear()

                for (document in result) {

                    val firstname = document.getString("firstname") ?: ""
                    val surname = document.getString("surname") ?: ""
                    val email = document.getString("email") ?: ""
                    val role = document.getString("role") ?: ""

                    if (role.lowercase() != "admin") {
                        usersList.add("$firstname $surname - $email - $role")
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Users Accounts",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {
            items(usersList) { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = user,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SalonSettingsScreen() {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    var commissionPercent by remember { mutableStateOf("") }
    var labourPercent by remember { mutableStateOf("") }
    var finisherPercent by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("settings")
            .document("salon_rules")
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    commissionPercent = document.getDouble("commissionPercent").toString()
                    labourPercent = document.getDouble("labourPercent").toString()
                    finisherPercent = document.getDouble("finisherPercent").toString()
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Salon Settings",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = commissionPercent,
            onValueChange = { commissionPercent = it },
            label = { Text("Commission Percent") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = labourPercent,
            onValueChange = { labourPercent = it },
            label = { Text("Labour Percent") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = finisherPercent,
            onValueChange = { finisherPercent = it },
            label = { Text("Finisher Percent") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                val commission = commissionPercent.toDoubleOrNull() ?: 0.0
                val labour = labourPercent.toDoubleOrNull() ?: 0.0
                val finisher = finisherPercent.toDoubleOrNull() ?: 0.0
                val total = commission + labour + finisher

                if (total > 100.0) {
                    Toast.makeText(context, "Total must be less than 100", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val settings = hashMapOf(
                    "commissionPercent" to commission,
                    "labourPercent" to labour,
                    "finisherPercent" to finisher
                )

                db.collection("settings")
                    .document("salon_rules")
                    .set(settings)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Settings updated successfully", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Failed to update settings", Toast.LENGTH_SHORT).show()
                    }

            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Settings")
        }
    }
}