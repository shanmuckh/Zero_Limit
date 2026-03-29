package com.example.me_vs_me.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Records completion status of a task for a specific date.
 *
 * @param id Auto-generated unique identifier
 * @param dateKey Date in "YYYY-MM-DD" format
 * @param taskId Foreign key to Task
 * @param isCompleted Whether the task was completed on this date
 */
@Entity(
    tableName = "task_logs",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["dateKey", "taskId"], unique = true),
        Index(value = ["taskId"])
    ]
)
data class TaskLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateKey: String,
    val taskId: Long,
    val isCompleted: Boolean
)
