package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val priority: String, // "HIGH", "MEDIUM", "LOW"
    val deadline: Long?,
    val isCompleted: Boolean = false,
    val subjectId: Int?,
    val subjectName: String? = null
)
