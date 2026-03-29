package com.example.me_vs_me.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.me_vs_me.ui.dashboard.components.AddTaskDialog
import com.example.me_vs_me.ui.dashboard.components.EditTaskDialog
import com.example.me_vs_me.ui.dashboard.components.AnalysisSidebar
import com.example.me_vs_me.ui.dashboard.components.DisciplineGraph
import com.example.me_vs_me.ui.dashboard.components.HeaderSection
import com.example.me_vs_me.ui.dashboard.components.StatsSummaryCard
import com.example.me_vs_me.ui.dashboard.components.TaskMatrix
import com.example.me_vs_me.ui.theme.DeepBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.state.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .verticalScroll(scrollState)
    ) {
        HeaderSection(
            targetDateMs = state.targetDateMs,
            onTargetGoalClick = viewModel::showDatePicker,
            onNotificationClick = viewModel::showTimePicker
        )

        Column(modifier = Modifier.padding(16.dp)) {
            val totalTasks = state.tasks.size
            val completedThisMonth = state.tasks.sumOf { it.completedDays }
            val totalPossible = totalTasks * state.viewedMonth.lengthOfMonth()
            val progressPercent = if (totalPossible > 0) {
                completedThisMonth.toFloat() / totalPossible * 100
            } else 0f

            StatsSummaryCard(
                month = state.viewedMonth,
                totalTasks = totalTasks,
                completedThisMonth = completedThisMonth,
                progressPercent = progressPercent
            )

            Spacer(modifier = Modifier.height(16.dp))

            TaskMatrix(
                tasks = state.tasks,
                taskLogs = state.taskLogs,
                dailyCompletion = state.dailyCompletion,
                viewedMonth = state.viewedMonth,
                selectedDate = state.selectedDate,
                getDateKey = viewModel::getDateKey,
                onDateSelected = viewModel::setSelectedDate,
                onPrevMonth = viewModel::prevMonth,
                onNextMonth = viewModel::nextMonth,
                onToggle = viewModel::toggleTask,
                onAddTask = viewModel::showAddTaskDialog,
                onEditTask = viewModel::showEditTaskDialog,
                onDeleteTask = viewModel::deleteTask
            )

            Spacer(modifier = Modifier.height(16.dp))

            DisciplineGraph(
                dailyCompletion = state.dailyCompletion,
                daysInMonth = state.viewedMonth.lengthOfMonth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnalysisSidebar(
                tasks = state.tasks,
                daysInMonth = state.viewedMonth.lengthOfMonth()
            )
        }
    }

    if (state.showEditTaskDialog && state.editingTaskId != null) {
        val taskId = state.editingTaskId!!
        EditTaskDialog(
            name = state.editingTaskName,
            onNameChange = viewModel::setEditingTaskName,
            onDismiss = viewModel::dismissEditTaskDialog,
            onConfirm = { viewModel.updateTask(taskId, it) },
            onDelete = { viewModel.deleteTask(taskId) }
        )
    }

    if (state.showAddTaskDialog) {
        AddTaskDialog(
            name = state.addTaskName,
            onNameChange = viewModel::setAddTaskName,
            onDismiss = viewModel::dismissAddTaskDialog,
            onConfirm = viewModel::addTask
        )
    }

    if (state.showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = viewModel::dismissDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { viewModel.setTargetDate(it) }
                        viewModel.dismissDatePicker()
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDatePicker) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (state.showTimePicker) {
        val timePickerState = rememberTimePickerState(
            is24Hour = false,
            initialHour = 9,
            initialMinute = 0
        )
        Dialog(onDismissRequest = viewModel::dismissTimePicker) {
            androidx.compose.material3.Surface(
                shape = androidx.compose.material3.MaterialTheme.shapes.extraLarge,
                color = com.example.me_vs_me.ui.theme.SurfaceDark
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Set Daily Reminder",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = com.example.me_vs_me.ui.theme.PrimaryPurple,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    TimePicker(state = timePickerState)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = viewModel::dismissTimePicker) {
                            Text("Cancel", color = com.example.me_vs_me.ui.theme.TextTertiary)
                        }
                        TextButton(
                            onClick = {
                                val h = timePickerState.hour.toString().padStart(2, '0')
                                val m = timePickerState.minute.toString().padStart(2, '0')
                                viewModel.setNotificationTime("$h:$m")
                                viewModel.dismissTimePicker()
                            }
                        ) {
                            Text("Set Reminder", color = com.example.me_vs_me.ui.theme.PrimaryPurple)
                        }
                    }
                }
            }
        }
    }
}
