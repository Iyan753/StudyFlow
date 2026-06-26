package com.studyflow.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit
) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Login",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                if (email.isBlank() || password.isBlank()) {

                    Toast.makeText(
                        context,
                        "Email dan Password wajib diisi",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@Button
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                    Toast.makeText(
                        context,
                        "Format email tidak valid",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@Button
                }

                auth.signInWithEmailAndPassword(
                    email,
                    password
                )
                    .addOnSuccessListener {

                        Toast.makeText(
                            context,
                            "Login Berhasil",
                            Toast.LENGTH_SHORT
                        ).show()

                        onLoginSuccess()

                    }
                    .addOnFailureListener {

                        Toast.makeText(
                            context,
                            it.message,
                            Toast.LENGTH_LONG
                        ).show()

                    }
            }
        ) {
            Text("Masuk")
        }

        TextButton(
            onClick = onRegisterClick
        ) {
            Text("Belum punya akun? Daftar")
        }
    }
}