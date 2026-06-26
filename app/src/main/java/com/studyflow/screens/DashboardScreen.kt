package com.studyflow.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.studyflow.models.Task
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.ExperimentalMaterial3Api
import com.studyflow.notification.AlarmScheduler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddTaskClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    var userName by remember {
        mutableStateOf("")
    }

    var tasks by remember {
        mutableStateOf<List<Task>>(emptyList())
    }
    val totalTask = tasks.size
    val nearestTask =
        tasks.minByOrNull {
            "${it.deadline} ${it.hour}:${it.minute}"
        }
    var selectedTask by remember {
        mutableStateOf<Task?>(null)
    }

    LaunchedEffect(Unit) {

        val uid = auth.currentUser?.uid ?: return@LaunchedEffect
        firestore
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {

                userName =
                    it.getString("name") ?: ""
            }

        firestore
            .collection("tasks")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->

                tasks = result.documents.mapNotNull {
                    it.toObject(Task::class.java)
                }

            }
    }

    Box(
        modifier = Modifier.fillMaxSize()
        )
    {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            )
            {

                var expanded by remember {
                    mutableStateOf(false)
                }

                TopAppBar(

                    title = {
                        Text("StudyFlow")
                    },

                    actions = {

                        IconButton(
                            onClick = {
                                expanded = true
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = null
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {

                            DropdownMenuItem(
                                text = {
                                    Text("Dashboard")
                                },
                                onClick = {
                                    expanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text("Profile")
                                },
                                onClick = {
                                    expanded = false
                                    onProfileClick()
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text("Tambah Tugas")
                                },
                                onClick = {
                                    expanded = false
                                    onAddTaskClick()
                                }
                            )
                        }
                    }
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "Halo, $userName 👋",
                    style = MaterialTheme.typography.headlineMedium
                )

            Text(
                text = "Selamat datang kembali",
                style = MaterialTheme.typography.bodyMedium
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "📋 Total Tugas",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = totalTask.toString(),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "⏰ Deadline Terdekat",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    if (nearestTask != null) {

                        Text(
                            text = nearestTask.title,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text =
                                "${nearestTask.deadline} ${
                                    nearestTask.hour.toString().padStart(2,'0')
                                }:${
                                    nearestTask.minute.toString().padStart(2,'0')
                                }"
                        )

                    } else {

                        Text(
                            text = "Belum ada tugas"
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Daftar Tugas",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn {


                items(tasks) { task ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {

                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(task.description)

                            Text(
                                text = "Deadline: ${task.deadline} ${
                                    task.hour.toString().padStart(2,'0')
                                }:${
                                    task.minute.toString().padStart(2,'0')
                                }"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Button(
                                    onClick = {
                                        selectedTask = task
                                    }
                                ) {
                                    Text("Edit")
                                }

                                Button(
                                    onClick = {

                                        firestore
                                            .collection("tasks")
                                            .document(task.id)
                                            .delete()
                                            .addOnSuccessListener {

                                                Toast.makeText(
                                                    context,
                                                    "Tugas dihapus",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                tasks = tasks.filter {
                                                    it.id != task.id
                                                }
                                            }
                                    }
                                ) {
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
            selectedTask?.let { task ->

                var title by remember {
                    mutableStateOf(task.title)
                }

                var description by remember {
                    mutableStateOf(task.description)
                }

                var deadline by remember {
                    mutableStateOf(task.deadline)
                }

                var showEditDatePicker by remember {
                    mutableStateOf(false)
                }

                var selectedHour by remember {
                    mutableStateOf(8)
                }

                var selectedMinute by remember {
                    mutableStateOf(0)
                }

                AlertDialog(
                    onDismissRequest = {
                        selectedTask = null
                    },

                    title = {
                        Text("Edit Tugas")
                    },

                    text = {

                        Column {

                            OutlinedTextField(
                                value = title,
                                onValueChange = {
                                    title = it
                                },
                                label = {
                                    Text("Judul")
                                }
                            )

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

                            Button(
                                onClick = {
                                    showEditDatePicker = true
                                }
                            ) {
                                Text("Ubah Tanggal")
                            }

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

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = selectedMinute.toString(),
                                onValueChange = {
                                    selectedMinute = it.toIntOrNull() ?: 0
                                },
                                label = {
                                    Text("Menit")
                                }
                            )
                        }
                    },

                    confirmButton = {

                        Button(
                            onClick = {

                                firestore
                                    .collection("tasks")
                                    .document(task.id)
                                    .update(
                                        mapOf(
                                            "title" to title,
                                            "description" to description,
                                            "deadline" to deadline,
                                            "hour" to selectedHour,
                                            "minute" to selectedMinute
                                        )
                                    )
                                    .addOnSuccessListener {

                                        tasks = tasks.map {

                                            if (it.id == task.id) {
                                                it.copy(
                                                    title = title,
                                                    description = description,
                                                    deadline = deadline,
                                                    hour = selectedHour,
                                                    minute = selectedMinute
                                                )
                                            } else {
                                                it
                                            }
                                        }
                                        val formatter =
                                            java.text.SimpleDateFormat(
                                                "dd/MM/yyyy HH:mm",
                                                java.util.Locale.getDefault()
                                            )

                                        val date = formatter.parse(
                                            "$deadline ${
                                                selectedHour.toString().padStart(2,'0')
                                            }:${
                                                selectedMinute.toString().padStart(2,'0')
                                            }"
                                        )

                                        if (date != null) {

                                            val now = System.currentTimeMillis()

                                            val reminderTime =
                                                date.time - (24 * 60 * 60 * 1000)

                                            if (reminderTime > now) {

                                                AlarmScheduler.scheduleReminder(
                                                    context = context,
                                                    title = title,
                                                    triggerAtMillis = reminderTime
                                                )

                                            } else {

                                                AlarmScheduler.scheduleReminder(
                                                    context = context,
                                                    title = title,
                                                    triggerAtMillis = now + 5000
                                                )
                                            }
                                        }

                                        selectedTask = null
                                    }
                            }
                        ) {
                            Text("Simpan")
                        }
                    },

                    dismissButton = {

                        Button(
                            onClick = {
                                selectedTask = null
                            }
                        ) {
                            Text("Batal")
                        }
                    }
                )
                if (showEditDatePicker) {

                    val datePickerState = rememberDatePickerState()

                    DatePickerDialog(
                        onDismissRequest = {
                            showEditDatePicker = false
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

                                    showEditDatePicker = false
                                }
                            ) {
                                Text("OK")
                            }
                        },

                        dismissButton = {

                            TextButton(
                                onClick = {
                                    showEditDatePicker = false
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
        FloatingActionButton(
            onClick = onAddTaskClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("+")
        }
    }
}