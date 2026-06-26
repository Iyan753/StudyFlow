package com.studyflow.models

data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val deadline: String = "",
    val hour: Int = 0,
    val minute: Int = 0,
    val userId: String = ""
)