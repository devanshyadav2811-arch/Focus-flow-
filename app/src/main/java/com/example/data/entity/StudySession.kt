package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int?, 
    val subjectName: String?,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null
)
