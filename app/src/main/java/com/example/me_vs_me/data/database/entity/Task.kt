package com.example.me_vs_me.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a habit/task that the user wants to track.
 *
 * @param id Auto-generated unique identifier
 * @param name Display name of the task
 * @param createdAt Timestamp when the task was created (milliseconds since epoch)
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
