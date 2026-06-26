package com.studyflow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {

    LaunchedEffect(Unit) {

        delay(2500)

        onSplashFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "📚",
                style =
                    MaterialTheme.typography.displayLarge
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "StudyFlow",
                style =
                    MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Atur tugas, capai masa depan"
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            CircularProgressIndicator()
        }
    }
}