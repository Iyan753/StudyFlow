package com.studyflow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit
) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),) {

        Text(
            text = "Register",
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

                if (email.isNotEmpty() && password.isNotEmpty()) {

                    auth.createUserWithEmailAndPassword(
                        email,
                        password
                    )
                        .addOnSuccessListener {
                            val uid = auth.currentUser?.uid ?: ""

                            val firestore =
                                com.google.firebase.firestore.FirebaseFirestore
                                    .getInstance()

                            val user =
                                com.studyflow.models.UserProfile(
                                    uid = uid,
                                    name = email.substringBefore("@"),
                                    email = email,
                                    bio = ""
                                )

                            firestore
                                .collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener {

                                    Toast.makeText(
                                        context,
                                        "Register Berhasil",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    onRegisterSuccess()
                                }
                                .addOnFailureListener {

                                    Toast.makeText(
                                        context,
                                        "Gagal simpan profil: ${it.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                        }
                        .addOnFailureListener {

                            Toast.makeText(
                                context,
                                it.message,
                                Toast.LENGTH_LONG
                            ).show()

                        }
                }
            }
        ) {
            Text("Daftar")
            TextButton(
                onClick = onLoginClick
            ) {
                Text("Sudah punya akun? Login")
            }
        }
    }
}