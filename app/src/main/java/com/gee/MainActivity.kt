package com.gee

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("signup") { SignUpScreen(navController) }
        composable("finisher") { Finisher() }
        composable("admin") { AdminScreen(navController) }
        composable("workers") { WorkersScreen() }
        composable("hairstyles") { HairstyleScreen() }
        composable("accounts") { AccountsScreen() }
        composable("settings") { SalonSettingsScreen() }
        composable("secretary_screen") { SecretaryScreen(navController) }
        composable("workers_available") { WorkersAvailableScreen(navController) }
        composable("worker_payment/{workerUid}") { backStackEntry ->
            val workerUid = backStackEntry.arguments?.getString("workerUid") ?: ""
            WorkerPaymentScreen(workerUid, navController)
        }

    }
}
@Composable
fun HomeScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var userRole by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf(currentUser?.email ?: "") }
    var userName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    userRole = document.getString("role") ?: ""
                    val firstName = document.getString("firstname") ?: ""
                    val surname = document.getString("surname") ?: ""
                    userName = "$firstName $surname".trim()
                }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                // ADMIN
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        if (userRole.lowercase() == "admin") {
                            navController.navigate("admin")
                        } else {
                            Toast.makeText(
                                context,
                                "Only admin can access this section",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Admin") },
                    label = { Text("Admin") }
                )

                // WORKER
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        if (userRole.lowercase() == "worker") {
                            navController.navigate("workers")
                        } else {
                            Toast.makeText(
                                context,
                                "Only workers can access this section",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Workers") },
                    label = { Text("Workers") }
                )

                // SECRETARY
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        if (userRole.lowercase() == "secretary") {
                            navController.navigate("secretary")
                        } else {
                            Toast.makeText(
                                context,
                                "Only secretary can access this section",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Secretary") },
                    label = { Text("Secretary") }
                )

                // FINISHER
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        if (userRole.lowercase() == "finisher") {
                            navController.navigate("finisher")
                        } else {
                            Toast.makeText(
                                context,
                                "Only finisher can access this section",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Finisher") },
                    label = { Text("Finisher") }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Welcome to the Salon System",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Name: $userName",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Email: $userEmail",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Role: ${userRole.replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Quick Access Button depending on role
            when (userRole.lowercase()) {
                "admin" -> {
                    Button(
                        onClick = { navController.navigate("admin") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go to Admin Dashboard")
                    }
                }

                "worker" -> {
                    Button(
                        onClick = { navController.navigate("workers") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go to Worker Dashboard")
                    }
                }

                "secretary" -> {
                    Button(
                        onClick = { navController.navigate("secretary") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go to Secretary Dashboard")
                    }
                }

                "finisher" -> {
                    Button(
                        onClick = { navController.navigate("finisher") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go to Finisher Dashboard")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    auth.signOut()
                    Toast.makeText(context, "Logged Out", Toast.LENGTH_SHORT).show()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout")
            }
        }
    }
}