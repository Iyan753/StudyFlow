package com.studyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.studyflow.screens.AddTaskScreen
import com.studyflow.ui.theme.StudyFlowTheme
import com.studyflow.screens.RegisterScreen
import androidx.compose.runtime.*
import com.studyflow.screens.LoginScreen
import com.studyflow.screens.DashboardScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.studyflow.notification.NotificationHelper
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import android.app.AlarmManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.studyflow.screens.ProfileScreen
import com.studyflow.screens.EditProfileScreen
import androidx.compose.material3.*
import com.studyflow.screens.SplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            val alarmManager =
                getSystemService(ALARM_SERVICE) as AlarmManager

            if (!alarmManager.canScheduleExactAlarms()) {

                val intent = Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                )

                startActivity(intent)
            }
        }
        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.POST_NOTIFICATIONS
                ),
                100
            )
        }

        enableEdgeToEdge()

        setContent {

            StudyFlowTheme {

                val currentUser = FirebaseAuth
                    .getInstance()
                    .currentUser

                var currentScreen by remember {
                    mutableStateOf("splash")
                }

                when (currentScreen) {
                    "splash" -> SplashScreen(

                        onSplashFinished = {

                            val currentUser =
                                FirebaseAuth.getInstance()
                                    .currentUser

                            currentScreen =
                                if (currentUser != null)
                                    "dashboard"
                                else
                                    "login"
                        }
                    )

                    "login" -> LoginScreen(
                        onLoginSuccess = {
                            currentScreen = "dashboard"
                        },
                        onRegisterClick = {
                            currentScreen = "register"
                        }
                    )

                    "register" -> RegisterScreen(
                        onRegisterSuccess = {
                            currentScreen = "dashboard"
                        },
                        onLoginClick = {
                            currentScreen = "login"
                        }
                    )

                    "dashboard" -> DashboardScreen(
                        onAddTaskClick = {
                            currentScreen = "addTask"
                        },
                        onLogoutClick = {
                            FirebaseAuth.getInstance().signOut()
                            currentScreen = "login"
                        },
                        onProfileClick = {
                            currentScreen = "profile"
                        }
                    )

                    "profile" -> ProfileScreen(
                        onLogoutClick = {
                            FirebaseAuth.getInstance().signOut()
                            currentScreen = "login"
                        },
                        onEditProfileClick = {
                            currentScreen = "editProfile"
                        }
                    )

                    "editProfile" -> EditProfileScreen(
                        onProfileUpdated = {
                            currentScreen = "profile"
                        }
                    )

                    "addTask" -> AddTaskScreen(
                        onTaskSaved = {
                            currentScreen = "dashboard"
                        },
                        onBackClick = {
                            currentScreen = "dashboard"
                        }
                    )
                }
            }
        }
    }
}

