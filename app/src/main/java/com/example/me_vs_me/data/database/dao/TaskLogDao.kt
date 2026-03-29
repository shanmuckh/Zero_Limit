package com.example.me_vs_me.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.me_vs_me.data.database.entity.TaskLog
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTaskLog(taskLog: TaskLog)

    @Query("SELECT * FROM task_logs WHERE dateKey = :dateKey AND taskId = :taskId")
    suspend fun getTaskLog(dateKey: String, taskId: Long): TaskLog?

    @Query("SELECT * FROM task_logs WHERE dateKey = :dateKey")
    fun getTaskLogsForDate(dateKey: String): Flow<List<TaskLog>>

    @Query("SELECT * FROM task_logs WHERE dateKey BETWEEN :startDate AND :endDate")
    fun getTaskLogsForDateRange(startDate: String, endDate: String): Flow<List<TaskLog>>

    @Query("SELECT * FROM task_logs WHERE taskId = :taskId AND dateKey BETWEEN :startDate AND :endDate")
    fun getTaskLogsForTaskInRange(taskId: Long, startDate: String, endDate: String): Flow<List<TaskLog>>

    @Query("SELECT COUNT(*) FROM task_logs WHERE dateKey = :dateKey AND isCompleted = 1")
    suspend fun getCompletedCountForDate(dateKey: String): Int

    @Query("SELECT COUNT(*) FROM task_logs WHERE dateKey = :dateKey")
    suspend fun getTotalLogsForDate(dateKey: String): Int

    @Query("SELECT COUNT(*) FROM task_logs WHERE taskId = :taskId AND dateKey BETWEEN :startDate AND :endDate AND isCompleted = 1")
    suspend fun getCompletedCountForTaskInRange(taskId: Long, startDate: String, endDate: String): Int

    @Query("SELECT COUNT(*) FROM task_logs WHERE dateKey BETWEEN :startDate AND :endDate AND isCompleted = 1")
    suspend fun getTotalCompletedInRange(startDate: String, endDate: String): Int

    @Query("SELECT COUNT(*) FROM task_logs WHERE dateKey BETWEEN :startDate AND :endDate")
    suspend fun getTotalLogsInRange(startDate: String, endDate: String): Int

    /**
     * Upserts a task log - inserts if not exists, updates if exists.
     * Uses the unique index on (dateKey, taskId).
     */
    @Query(
        """
        INSERT INTO task_logs (dateKey, taskId, isCompleted)
        VALUES (:dateKey, :taskId, :isCompleted)
        ON CONFLICT(dateKey, taskId) DO UPDATE SET isCompleted = :isCompleted
        """
    )
    suspend fun upsertTaskLog(dateKey: String, taskId: Long, isCompleted: Boolean)
}
