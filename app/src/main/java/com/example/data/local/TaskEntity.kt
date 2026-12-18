package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val note: String = "",
    val dateEpochDay: Long,
    val hour: Int,
    val minute: Int,
    val remindBeforeMinutes: Int = 15,
    val ringEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val category: String = "Công việc",
    val createdAtMillis: Long = System.currentTimeMillis()
)
