package com.example.me_vs_me.ui.dashboard

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.me_vs_me.data.database.AppDatabase
import com.example.me_vs_me.data.repository.TaskRepository
import com.example.me_vs_me.data.settings.SettingsDataStore
import com.example.me_vs_me.notifications.ReminderReceiver
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Calendar

data class DashboardState(
    val tasks: List<TaskRepository.TaskWithStats> = emptyList(),
    val taskLogs: Map<Pair<String, Long>, Boolean> = emptyMap(),
    val dailyCompletion: Map<Int, Float> = emptyMap(),
    val viewedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val targetDateMs: Long? = null,
    val notificationTime: String? = null,
    val notificationsEnabled: Boolean = false,
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val showAddTaskDialog: Boolean = false,
    val addTaskName: String = "",
    val showEditTaskDialog: Boolean = false,
    val editingTaskId: Long? = null,
    val editingTaskName: String = ""
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repo = TaskRepository(db.taskDao(), db.taskLogDao())
    private val settings = SettingsDataStore(application)

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val _viewedMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _showDatePicker = MutableStateFlow(false)
    private val _showTimePicker = MutableStateFlow(false)
    private val _showAddTaskDialog = MutableStateFlow(false)
    private val _addTaskName = MutableStateFlow("")
    private val _showEditTaskDialog = MutableStateFlow(false)
    private val _editingTaskId = MutableStateFlow<Long?>(null)
    private val _editingTaskName = MutableStateFlow("")

    private val dataFlow = _viewedMonth.flatMapLatest { month ->
        combine(
            repo.getTasksWithMonthlyStats(month),
            repo.getTaskLogsForDateRange(
                month.atDay(1).format(dateFormatter),
                month.atEndOfMonth().format(dateFormatter)
            ),
            repo.getDailyCompletionPercentages(month)
        ) { tasks, logs, daily ->
            DataSnapshot(tasks, logs, daily)
        }
    }

    private data class DataSnapshot(
        val tasks: List<TaskRepository.TaskWithStats>,
        val logs: List<com.example.me_vs_me.data.database.entity.TaskLog>,
        val dailyCompletion: Map<Int, Float>
    )

    val state: StateFlow<DashboardState> = combine(
        dataFlow,
        settings.targetDate,
        settings.notificationTime,
        settings.notificationsEnabled,
        _viewedMonth,
        _selectedDate,
        _showDatePicker,
        _showTimePicker,
        _showAddTaskDialog,
        _addTaskName,
        _showEditTaskDialog,
        _editingTaskId,
        _editingTaskName
    ) { args ->
        val data = args[0] as DataSnapshot
        val targetDate = args[1] as Long?
        val notifyTime = args[2] as String?
        val notifyEnabled = args[3] as Boolean
        val viewedM = args[4] as YearMonth
        val selectedD = args[5] as LocalDate
        val showDP = args[6] as Boolean
        val showTP = args[7] as Boolean
        val showAddD = args[8] as Boolean
        val addN = args[9] as String
        val showEditD = args[10] as Boolean
        val editId = args[11] as Long?
        val editN = args[12] as String

        val logsMap = data.logs.associate { (it.dateKey to it.taskId) to it.isCompleted }
        
        DashboardState(
            tasks = data.tasks,
            taskLogs = logsMap,
            dailyCompletion = data.dailyCompletion,
            viewedMonth = viewedM,
            selectedDate = selectedD,
            targetDateMs = targetDate,
            notificationTime = notifyTime,
            notificationsEnabled = notifyEnabled,
            showDatePicker = showDP,
            showTimePicker = showTP,
            showAddTaskDialog = showAddD,
            addTaskName = addN,
            showEditTaskDialog = showEditD,
            editingTaskId = editId,
            editingTaskName = editN
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    fun prevMonth() { _viewedMonth.update { it.minusMonths(1) } }
    fun nextMonth() { _viewedMonth.update { it.plusMonths(1) } }
    fun setViewedMonth(month: YearMonth) { _viewedMonth.value = month }
    fun setSelectedDate(date: LocalDate) { 
        _selectedDate.value = date 
        if (YearMonth.from(date) != _viewedMonth.value) {
            _viewedMonth.value = YearMonth.from(date)
        }
    }

    fun toggleTask(dateKey: String, taskId: Long) {
        viewModelScope.launch {
            val current = repo.getTaskLog(dateKey, taskId)
            val newValue = !(current?.isCompleted ?: false)
            repo.toggleTaskCompletion(dateKey, taskId, newValue)
            updateWidget()
        }
    }

    fun addTask(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repo.insertTask(name.trim())
                _showAddTaskDialog.value = false
                _addTaskName.value = ""
                updateWidget()
            }
        }
    }

    fun updateTask(taskId: Long, newName: String) {
        viewModelScope.launch {
            val task = repo.getTaskById(taskId) ?: return@launch
            repo.updateTask(task.copy(name = newName.trim()))
            _showEditTaskDialog.value = false
            _editingTaskId.value = null
            _editingTaskName.value = ""
            updateWidget()
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repo.deleteTaskById(taskId)
            _showEditTaskDialog.value = false
            _editingTaskId.value = null
            updateWidget()
        }
    }

    fun showEditTaskDialog(taskId: Long, currentName: String) {
        _editingTaskId.value = taskId
        _editingTaskName.value = currentName
        _showEditTaskDialog.value = true
    }

    fun dismissEditTaskDialog() {
        _showEditTaskDialog.value = false
        _editingTaskId.value = null
        _editingTaskName.value = ""
    }

    fun setEditingTaskName(name: String) { _editingTaskName.value = name }

    fun showAddTaskDialog() { _showAddTaskDialog.value = true }
    fun dismissAddTaskDialog() {
        _showAddTaskDialog.value = false
        _addTaskName.value = ""
    }

    fun setAddTaskName(name: String) { _addTaskName.value = name }

    fun setTargetDate(timestamp: Long) {
        viewModelScope.launch { settings.setTargetDate(timestamp) }
    }

    fun clearTargetDate() {
        viewModelScope.launch { settings.clearTargetDate() }
    }

    fun showDatePicker() { _showDatePicker.value = true }
    fun dismissDatePicker() { _showDatePicker.value = false }

    fun setNotificationTime(time: String) {
        viewModelScope.launch { 
            settings.setNotificationTime(time)
            settings.setNotificationsEnabled(true)
            scheduleReminder(time)
        }
    }

    private fun scheduleReminder(time: String) {
        val parts = time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settings.setNotificationsEnabled(enabled) }
    }

    fun showTimePicker() { _showTimePicker.value = true }
    fun dismissTimePicker() { _showTimePicker.value = false }

    fun getDateKey(date: LocalDate): String {
        return date.format(dateFormatter)
    }

    private fun updateWidget() {
        com.example.me_vs_me.widget.MeVsMeWidget.updateAll(getApplication())
    }
}
