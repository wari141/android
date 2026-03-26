package com.gee

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Invalid Email or Password", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Sign in") }
        Spacer(modifier = Modifier.height(10.dp))
        TextButton(
            onClick = {
                navController.navigate("signup")
            }
        ) { Text("Don't have an Account? SignUp") }
    }

}

@Composable
fun SecretaryScreen(navController: NavController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val db = FirebaseFirestore.getInstance()

    var userRole by remember { mutableStateOf("") }
    var accessChecked by remember { mutableStateOf(false) }

    var workers by remember { mutableStateOf(listOf<WorkerItem>()) }
    var hairstyles by remember { mutableStateOf(listOf<HairstyleData>()) }

    var selectedWorkerName by remember { mutableStateOf("") }
    var selectedWorkerEmail by remember { mutableStateOf("") }
    var selectedWorkerUid by remember { mutableStateOf("") }

    var selectedStyleName by remember { mutableStateOf("") }
    var selectedStyleId by remember { mutableStateOf("") }
    var selectedCommission by remember { mutableStateOf(0.0) }

    var workerExpanded by remember { mutableStateOf(false) }
    var styleExpanded by remember { mutableStateOf(false) }

    val confirmedJobs = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    userRole = document.getString("role") ?: ""
                    accessChecked = true

                    if (userRole.lowercase() != "secretary") {
                        Toast.makeText(
                            context,
                            "Access denied. Only secretary can open this screen.",
                            Toast.LENGTH_LONG
                        ).show()
                        navController.popBackStack()
                    } else {
                        // Load Workers
                        db.collection("users")
                            .whereEqualTo("role", "worker")
                            .get()
                            .addOnSuccessListener { result ->
                                val list = mutableListOf<WorkerItem>()
                                for (doc in result) {
                                    val name = (doc.getString("firstname") ?: "") + " " + (doc.getString("surname") ?: "")
                                    list.add(WorkerItem(doc.id, name, doc.getString("email") ?: ""))
                                }
                                workers = list
                            }

                        // Load Hairstyles
                        db.collection("hairstyles")
                            .get()
                            .addOnSuccessListener { result ->
                                val list = mutableListOf<HairstyleData>()
                                for (doc in result) {
                                    list.add(
                                        HairstyleData(
                                            id = doc.id,
                                            styleName = doc.getString("styleName") ?: "",
                                            commission = doc.getDouble("commission") ?: 0.0
                                        )
                                    )
                                }
                                hairstyles = list
                            }
                    }
                }
                .addOnFailureListener {
                    accessChecked = true
                    Toast.makeText(context, "Failed to check access", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
        }
    }

    if (!accessChecked) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Checking access...")
        }
        return
    }

    if (userRole.lowercase() != "secretary") return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Secretary Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Select Worker
        Box {
            OutlinedTextField(
                value = selectedWorkerName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Worker") },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { workerExpanded = true }
            )

            DropdownMenu(
                expanded = workerExpanded,
                onDismissRequest = { workerExpanded = false }
            ) {
                workers.forEach { worker ->
                    DropdownMenuItem(
                        text = { Text("${worker.name} (${worker.email})") },
                        onClick = {
                            selectedWorkerName = worker.name
                            selectedWorkerEmail = worker.email
                            selectedWorkerUid = worker.uid
                            workerExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Select Hairstyle
        Box {
            OutlinedTextField(
                value = selectedStyleName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Hairstyle") },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { styleExpanded = true }
            )

            DropdownMenu(
                expanded = styleExpanded,
                onDismissRequest = { styleExpanded = false }
            ) {
                hairstyles.forEach { style ->
                    DropdownMenuItem(
                        text = { Text(style.styleName) },
                        onClick = {
                            selectedStyleName = style.styleName
                            selectedStyleId = style.id
                            selectedCommission = style.commission
                            styleExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedWorkerName.isNotEmpty() && selectedStyleName.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Worker: $selectedWorkerName")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Email: $selectedWorkerEmail")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Hairstyle: $selectedStyleName")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Commission: $selectedCommission")

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val calendar = Calendar.getInstance()
                            val exactDay = calendar.get(Calendar.DAY_OF_MONTH)
                            val exactMonth = calendar.get(Calendar.MONTH) + 1
                            val exactYear = calendar.get(Calendar.YEAR)

                            val exactDate = java.text.SimpleDateFormat(
                                "yyyy-MM-dd",
                                java.util.Locale.getDefault()
                            ).format(java.util.Date())

                            val exactTime = java.text.SimpleDateFormat(
                                "hh:mm a",
                                java.util.Locale.getDefault()
                            ).format(java.util.Date())

                            val exactDayName = java.text.SimpleDateFormat(
                                "EEEE",
                                java.util.Locale.getDefault()
                            ).format(java.util.Date())

                            val job = hashMapOf(
                                "workerEmail" to selectedWorkerEmail,
                                "workerName" to selectedWorkerName,
                                "workerUid" to selectedWorkerUid,
                                "hairstyleId" to selectedStyleId,
                                "styleName" to selectedStyleName,
                                "earning" to selectedCommission,
                                "timestamp" to com.google.firebase.Timestamp.now(),
                                "exactDay" to exactDay,
                                "exactMonth" to exactMonth,
                                "exactYear" to exactYear,
                                "exactDate" to exactDate,
                                "exactTime" to exactTime,
                                "exactDayName" to exactDayName
                            )

                            db.collection("secretary_jobs")
                                .add(job)
                                .addOnSuccessListener {
                                    confirmedJobs.add(
                                        "$selectedWorkerName - $selectedStyleName - $selectedCommission"
                                    )

                                    selectedWorkerName = ""
                                    selectedWorkerEmail = ""
                                    selectedWorkerUid = ""
                                    selectedStyleName = ""
                                    selectedStyleId = ""
                                    selectedCommission = 0.0

                                    Toast.makeText(
                                        context,
                                        "Work confirmed successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(
                                        context,
                                        "Failed to save confirmation",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirm Work")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Confirmed Work",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(confirmedJobs) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = item,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}