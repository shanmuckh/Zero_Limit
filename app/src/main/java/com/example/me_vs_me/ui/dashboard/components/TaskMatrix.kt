package com.example.me_vs_me.ui.dashboard.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.me_vs_me.data.repository.TaskRepository
import com.example.me_vs_me.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskMatrix(
    tasks: List<TaskRepository.TaskWithStats>,
    taskLogs: Map<Pair<String, Long>, Boolean>,
    dailyCompletion: Map<Int, Float>,
    viewedMonth: YearMonth,
    selectedDate: LocalDate,
    getDateKey: (LocalDate) -> String,
    onDateSelected: (LocalDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggle: (String, Long) -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (Long, String) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    val daysInMonth = viewedMonth.lengthOfMonth()
    val firstDayOfMonth = viewedMonth.atDay(1).dayOfWeek
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceDark)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev", tint = PrimaryPurple)
            }
            
            Text(
                text = viewedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryPurple
            )

            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = PrimaryPurple)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calendar Grid Header
        Row(modifier = Modifier.fillMaxWidth()) {
            val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val offset = firstDayOfMonth.value - 1
        val totalCells = daysInMonth + offset
        val rows = (totalCells + 6) / 7

        repeat(rows) { rowIndex ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { colIndex ->
                    val dayOfMonth = rowIndex * 7 + colIndex - offset + 1
                    if (dayOfMonth in 1..daysInMonth) {
                        val date = viewedMonth.atDay(dayOfMonth)
                        val isToday = date == today
                        val isSelected = date == selectedDate
                        val completion = dailyCompletion[dayOfMonth] ?: 0f
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> PrimaryPurple
                                        completion > 0 -> PrimaryPurple.copy(alpha = (0.2f + (completion / 100f) * 0.6f))
                                        else -> BorderSubtle
                                    }
                                )
                                .border(
                                    width = if (isToday) 2.dp else 0.dp,
                                    color = if (isToday) (if (isSelected) Color.White else PrimaryPurple) else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onDateSelected(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$dayOfMonth",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.Black else TextPrimary,
                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val selectedDateKey = getDateKey(selectedDate)
        Text(
            text = if (selectedDate == today) "Today's Tasks" else "Tasks for ${selectedDate.format(DateTimeFormatter.ofPattern("MMM dd"))}",
            style = MaterialTheme.typography.labelMedium,
            color = TextTertiary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Task List for Selected Date
        tasks.forEach { (task, _) ->
            var showMenu by remember { mutableStateOf(false) }
            val isCompleted = taskLogs[selectedDateKey to task.id] ?: false

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(SurfaceMedium)
                    .combinedClickable(
                        onClick = { onToggle(selectedDateKey, task.id) },
                        onLongClick = { showMenu = true }
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) PrimaryPurple else Color.Transparent)
                        .border(1.dp, if (isCompleted) PrimaryPurple else BorderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isCompleted) TextTertiary else TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(20.dp), tint = TextTertiary)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit Name") },
                            onClick = { onEditTask(task.id, task.name); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Edit, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Task") },
                            onClick = { onDeleteTask(task.id); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onAddTask,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add New Task")
        }
    }
}
