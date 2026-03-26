package com.gee

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

@Composable
fun SignUpScreen(navController: NavController){
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    var firstName by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = firstName,
            onValueChange = {firstName = it},
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = surname,
            onValueChange = {surname = it},
            label = { Text("Surname") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {email = it},
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {password = it},
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {confirmPassword = it},
            label = { Text("Confirm Your Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (firstName.isEmpty()||surname.isEmpty()||email.isEmpty()||password.isEmpty()||confirmPassword.isEmpty()){
                    Toast.makeText(context,"Please fill all fields", Toast.LENGTH_SHORT).show()
                }else if (password != confirmPassword){
                    Toast.makeText(context, "Password does not match", Toast.LENGTH_SHORT).show()
                }else{
                    auth.createUserWithEmailAndPassword(email  , password)
                        .addOnCompleteListener { task ->
                            if(task.isSuccessful){
                                val userId = auth.currentUser?.uid
                                if (userId != null) {
                                    val user = hashMapOf(
                                        "firstname" to firstName,
                                        "surname" to surname,
                                        "email" to email,
                                        "role" to "worker"
                                    )
                                    db.collection("users")
                                        .document(userId)
                                        .set(user)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Account created successfully", Toast.LENGTH_SHORT).show()
                                            navController.navigate("Login")
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(context, "Error saving user: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            }else{
                                Toast.makeText(context,task.exception?.message, Toast.LENGTH_LONG).show()
                            }
                        }
                }
            }, modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create account")
        }
        Spacer(modifier = Modifier.height(10.dp))
        TextButton(
            onClick = {navController.navigate("Login")}
        ) {
            Text("Already Have an account? Sign in")
        }
    }
}
