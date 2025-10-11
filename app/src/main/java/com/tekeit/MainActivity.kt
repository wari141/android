package com.tekeit


import android.R.attr.password
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.tekeit.ui.theme.TekeitTheme
import com.github.javafaker.Faker

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TekeitTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Home(innerPadding)

                }
            }
        }
    }
}

@Composable
fun Home(innerPaddingValues: PaddingValues = PaddingValues(0.dp)) {
    val db = Firebase.database.getReference("francis")
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }


        val context = LocalContext.current
        var isLoading by remember { (mutableStateOf(false)) }

        val faker = Faker()
        Column {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()

            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)

            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth") },
                modifier = Modifier.fillMaxWidth()

            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                if (name.isNotBlank() && email.isNotBlank() && dob.isNotBlank()) {
                    val student = personal_details(name, email, dob, )
                    db.push().setValue(student).addOnSuccessListener {
                        isLoading = false
                        name = ""
                        email = ""
                        dob = ""
                        Toast.makeText(context, "Registration Successful", Toast.LENGTH_SHORT)
                            .show()
                    }.addOnFailureListener {
                        isLoading = false
                        Toast.makeText(context, "Registration Failed", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    name = faker.name().fullName()
                    email = faker.internet().emailAddress()
                    dob = faker.date().birthday(17, 24).toString()

                }
            }, modifier = Modifier.fillMaxWidth()) {
                when {
                    isLoading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    else -> Text("Register")
                }

            }
            Button(onClick = {
                val intent = Intent(context, userActivity::class.java)
                context.startActivity(intent)
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Show data")
            }
        }
    }


data class personal_details(
    val name: String = "",
    val email: String = "",
    val dob: String = "",
    val password: String = ""
)