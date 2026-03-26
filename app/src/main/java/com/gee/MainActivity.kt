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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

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
fun AppNavigation(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login"){
        composable("login") { LoginScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("signup") { SignUpScreen(navController) }
        composable("finisher") { Finisher() }
        composable("admin") { AdminScreen(navController) }
        composable ("workers"){ WorkersScreen() }
        composable("hairstyles"){ HairstyleScreen() }
        composable("accounts"){ AccountsScreen() }
        composable("settings"){ SalonSettingsScreen() }
        composable("workers_available"){ WorkersAvailableScreen(navController) }
        composable ("worker_payment/{workerUid}") { backStackEntry ->
            val workerUid = backStackEntry.arguments?.getString("workerUid") ?: ""
            WorkerPaymentScreen(workerUid, navController)
        }

    }
}

@Composable
fun HomeScreen(navController: NavController){
   val  auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    
    Scaffold(
        bottomBar = {
            NavigationBar{
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        val user = FirebaseAuth.getInstance().currentUser
                        if (user?.email == "admin@gmail.com"){
                            navController.navigate("admin")
                        }else{
                            Toast.makeText(context, "Only admin can Access this section", Toast.LENGTH_SHORT).show()
                        }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Admin") },
                    label = {Text("Admin")}
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {navController.navigate("workers")},
                    icon = { Icon(Icons.Default.Group, contentDescription = "Workers") },
                    label = {Text("Workers")}
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {navController.navigate("finisher")},
                    icon = { Icon(Icons.Default.Group, contentDescription = "Finisher") },
                    label = {Text("Finisher")}
                )
            }
        }
    ) {padding ->
      Column(
          modifier = Modifier.fillMaxSize()
              .padding(padding),
          verticalArrangement = Arrangement.Center

      ) {
          Text(
              text = "welcome to the Salon System",
              style = MaterialTheme.typography.headlineMedium,
              modifier = Modifier.padding(16.dp)
          )
          
          Spacer(modifier = Modifier.height(20.dp))
          
          Button(
              onClick = {
                  auth.signOut()
                  Toast.makeText(context, "Logged Out", Toast.LENGTH_SHORT).show()
                  navController.navigate("login") {
                      popUpTo("home") { inclusive = true }
                  }
              },
              modifier = Modifier.padding(16.dp)
          ) {
              Text("Logout")
          }
      }
    }
}
