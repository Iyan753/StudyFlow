package com.studyflow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun EditProfileScreen(
    onProfileUpdated: () -> Unit
) {

    val context = LocalContext.current

    val auth = FirebaseAuth.getInstance()

    val firestore = FirebaseFirestore.getInstance()

    var name by remember {
        mutableStateOf("")
    }

    var bio by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        val uid =
            auth.currentUser?.uid ?: return@LaunchedEffect

        firestore
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {

                name =
                    it.getString("name") ?: ""

                bio =
                    it.getString("bio") ?: ""
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Edit Profil",
            style =
                MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            label = {
                Text("Nama")
            }
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedTextField(
            value = bio,
            onValueChange = {
                bio = it
            },
            label = {
                Text("Bio")
            }
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Button(
            onClick = {

                val uid =
                    auth.currentUser?.uid
                        ?: return@Button

                firestore
                    .collection("users")
                    .document(uid)
                    .update(
                        mapOf(
                            "name" to name,
                            "bio" to bio
                        )
                    )
                    .addOnSuccessListener {

                        Toast.makeText(
                            context,
                            "Profil diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()

                        onProfileUpdated()
                    }
            }
        ) {

            Text("Simpan")
        }
    }
}