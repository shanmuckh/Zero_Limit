package com.example.me_vs_me.data.repository

import com.example.me_vs_me.data.database.dao.TaskDao
import com.example.me_vs_me.data.database.dao.TaskLogDao
import com.example.me_vs_me.data.database.entity.Task
import com.example.me_vs_me.data.database.entity.TaskLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class TaskRepository(
    private val taskDao: TaskDao,
    private val taskLogDao: TaskLogDao
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun getTaskById(id: Long) = taskDao.getTaskById(id)

    suspend fun insertTask(name: String): Long {
        val task = Task(name = name)
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Long) = taskDao.deleteTaskById(id)

    fun getTaskLogsForDateRange(startDate: String, endDate: String): Flow<List<TaskLog>> =
        taskLogDao.getTaskLogsForDateRange(startDate, endDate)

    suspend fun toggleTaskCompletion(dateKey: String, taskId: Long, isCompleted: Boolean) {
        taskLogDao.upsertTaskLog(dateKey, taskId, isCompleted)
    }

    suspend fun getTaskLog(dateKey: String, taskId: Long): TaskLog? =
        taskLogDao.getTaskLog(dateKey, taskId)

    suspend fun getCompletedCountForDate(dateKey: String) =
        taskLogDao.getCompletedCountForDate(dateKey)

    suspend fun getTotalLogsForDate(dateKey: String) =
        taskLogDao.getTotalLogsForDate(dateKey)

    fun getTasksWithMonthlyStats(month: YearMonth): Flow<List<TaskWithStats>> {
        val (start, end) = dateRangeForMonth(month)
        return combine(
            taskDao.getAllTasks(),
            taskLogDao.getTaskLogsForDateRange(start, end)
        ) { tasks, logs ->
            tasks.map { task ->
                val completed = logs.count { it.taskId == task.id && it.isCompleted }
                TaskWithStats(task, completed)
            }
        }
    }

    fun getDailyCompletionPercentages(month: YearMonth): Flow<Map<Int, Float>> {
        val (start, end) = dateRangeForMonth(month)
        return taskLogDao.getTaskLogsForDateRange(start, end).combine(
            taskDao.getTaskCountFlow()
        ) { logs, taskCount ->
            if (taskCount == 0) emptyMap()
            else {
                val byDay = logs.groupBy { log ->
                    LocalDate.parse(log.dateKey, dateFormatter).dayOfMonth
                }
                byDay.mapValues { (_, dayLogs) ->
                    val completed = dayLogs.count { it.isCompleted }
                    (completed.toFloat() / taskCount * 100).coerceIn(0f, 100f)
                }
            }
        }
    }

    fun dateRangeForMonth(month: YearMonth): Pair<String, String> {
        val start = month.atDay(1).format(dateFormatter)
        val end = month.atEndOfMonth().format(dateFormatter)
        return start to end
    }

    suspend fun getCurrentStreak(): Int {
        val today = LocalDate.now()
        val taskCount = taskDao.getTaskCount()
        if (taskCount == 0) return 0
        var streak = 0
        var date = today
        // If today is not finished, we check if yesterday was finished to keep streak alive
        val todayCompleted = taskLogDao.getCompletedCountForDate(date.format(dateFormatter))
        if (todayCompleted < taskCount) {
            date = date.minusDays(1)
        }
        
        while (true) {
            val dateKey = date.format(dateFormatter)
            val completed = taskLogDao.getCompletedCountForDate(dateKey)
            if (completed < taskCount) break
            streak++
            date = date.minusDays(1)
        }
        return streak
    }

    suspend fun getTodayStats(): TodayStats {
        val today = LocalDate.now().format(dateFormatter)
        val total = taskDao.getTaskCount()
        val completed = taskLogDao.getCompletedCountForDate(today)
        val incomplete = (total - completed).coerceAtLeast(0)
        val streak = getCurrentStreak()
        
        // Get last 7 days percentages for the widget graph
        val last7Days = (0..6).map { i ->
            val date = LocalDate.now().minusDays(i.toLong())
            val dateKey = date.format(dateFormatter)
            val comp = taskLogDao.getCompletedCountForDate(dateKey)
            if (total == 0) 0f else (comp.toFloat() / total * 100)
        }.reversed()

        return TodayStats(total, completed, incomplete, streak, last7Days)
    }

    data class TaskWithStats(val task: Task, val completedDays: Int)
    data class TodayStats(val total: Int, val completed: Int, val incomplete: Int, val streak: Int, val last7Days: List<Float>)
}
