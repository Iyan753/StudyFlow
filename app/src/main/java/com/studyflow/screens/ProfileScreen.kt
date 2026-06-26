package com.studyflow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.studyflow.models.UserProfile
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment


@Composable
fun ProfileScreen(
    onLogoutClick: () -> Unit,
    onEditProfileClick: () -> Unit
) {

    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    var user by remember {
        mutableStateOf(UserProfile())
    }

    LaunchedEffect(Unit) {

        val uid =
            auth.currentUser?.uid ?: return@LaunchedEffect

        firestore
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {


                user =
                    it.toObject(
                        UserProfile::class.java
                    ) ?: UserProfile()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier.size(100.dp),
            shape = CircleShape
        ) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "👤",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Email",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(user.email)

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Bio",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(user.bio)
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Button(
            onClick = onEditProfileClick
        ) {
            Text("Edit Profil")
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = "StudyFlow v1.0"
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Button(
            onClick = onLogoutClick
        ) {
            Text("Logout")
        }
    }
}