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
import com.studyflow.models.Task
import java.util.UUID
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import com.studyflow.notification.AlarmScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onTaskSaved: () -> Unit,
    onBackClick: () -> Unit
) {

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var deadline by remember {
        mutableStateOf("")
    }
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    var selectedHour by remember {
        mutableStateOf(8)
    }

    var selectedMinute by remember {
        mutableStateOf(0)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    )
    {

        Button(
            onClick = onBackClick
        ) {
            Text("← Kembali")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tambah Tugas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
            },
            label = {
                Text("Judul")
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
            },
            label = {
                Text("Deskripsi")
            }
        )
        Text(
            text = if (deadline.isEmpty())
                "Belum memilih tanggal"
            else
                "Deadline: $deadline"
        )

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = selectedHour.toString(),
            onValueChange = {
                selectedHour = it.toIntOrNull() ?: 0
            },
            label = {
                Text("Jam")
            }
        )

        OutlinedTextField(
            value = selectedMinute.toString(),
            onValueChange = {
                selectedMinute = it.toIntOrNull() ?: 0
            },
            label = {
                Text("Menit")
            }
        )

        Button(
            onClick = {
                showDatePicker = true
            }
        ) {
            Text("Pilih Tanggal")
        }


        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                if (title.isBlank()) {
                    Toast.makeText(
                        context,
                        "Judul wajib diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                if (deadline.isBlank()) {
                    Toast.makeText(
                        context,
                        "Pilih tanggal dulu",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                val uid = auth.currentUser?.uid ?: return@Button

                val taskId = UUID.randomUUID().toString()


                val task = Task(
                    id = taskId,
                    title = title,
                    description = description,
                    deadline = deadline,
                    hour = selectedHour,
                    minute = selectedMinute,
                    userId = uid
                )

                firestore
                    .collection("tasks")
                    .document(taskId)
                    .set(task)
                    .addOnSuccessListener {

                        Toast.makeText(
                            context,
                            "Tugas berhasil disimpan",
                            Toast.LENGTH_SHORT
                        ).show()
                        val formatter =
                            java.text.SimpleDateFormat(
                                "dd/MM/yyyy HH:mm",
                                java.util.Locale.getDefault()
                            )

                        val date = try {

                            formatter.parse(
                                "$deadline ${
                                    selectedHour.toString().padStart(2,'0')
                                }:${
                                    selectedMinute.toString().padStart(2,'0')
                                }"
                            )

                        } catch (e: Exception) {

                            null
                        }

                        if (date != null) {

                            val now = System.currentTimeMillis()

                            val reminderTime =
                                date.time - (24 * 60 * 60 * 1000)

                            if (reminderTime > now) {

                                // Deadline masih lebih dari 1 hari
                                AlarmScheduler.scheduleReminder(
                                    context = context,
                                    title = title,
                                    triggerAtMillis = reminderTime
                                )

                            } else {

                                // Deadline kurang dari 1 hari
                                AlarmScheduler.scheduleReminder(
                                    context = context,
                                    title = title,
                                    triggerAtMillis = now + 5000
                                )
                            }
                        }

                        onTaskSaved()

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
            Text("Simpan")
        }
        if (showDatePicker) {

            val datePickerState = rememberDatePickerState()

            DatePickerDialog(
                onDismissRequest = {
                    showDatePicker = false
                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            val millis =
                                datePickerState.selectedDateMillis

                            if (millis != null) {

                                val formatter =
                                    java.text.SimpleDateFormat(
                                        "dd/MM/yyyy",
                                        java.util.Locale.getDefault()
                                    )

                                deadline =
                                    formatter.format(
                                        java.util.Date(millis)
                                    )
                            }

                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {
                            showDatePicker = false
                        }
                    ) {
                        Text("Batal")
                    }
                }
            ) {

                DatePicker(
                    state = datePickerState
                )
            }
        }
    }

}