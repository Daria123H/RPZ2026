package com.example.todolist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolist.data.entity.Task
import com.example.todolist.data.entity.User
import com.example.todolist.util.DAY_MILLIS
import com.example.todolist.util.Formatters
import com.example.todolist.util.Priority
import com.example.todolist.util.Status
import com.example.todolist.util.startOfDay
import com.example.todolist.viewmodel.TaskViewModel

/** Головна: завдання на сьогодні, найближчі дедлайни, прогрес за день. */
@Composable
fun HomeScreen(user: User, viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsState()

    val now = System.currentTimeMillis()
    val dayStart = startOfDay(now)
    val dayEnd = dayStart + DAY_MILLIS

    val today = tasks.filter { it.dueDate in dayStart until dayEnd }
    val todayDone = today.count { it.status == Status.COMPLETED }
    val progress = if (today.isEmpty()) 0f else todayDone / today.size.toFloat()

    val upcoming = tasks
        .filter { it.status != Status.COMPLETED && it.dueDate >= now }
        .sortedBy { it.dueDate }
        .take(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Привіт, ${user.username}!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text("Плануйте свій день.")

        Spacer(Modifier.height(20.dp))

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("Прогрес за сьогодні", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("${(progress * 100).toInt()}%", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("$todayDone із ${today.size} завдань на сьогодні виконано")
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Завдання на сьогодні", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (today.isEmpty()) {
            Text("На сьогодні завдань немає.")
        } else {
            today.forEach { TaskRow(it) }
        }

        Spacer(Modifier.height(20.dp))
        Text("Найближчі дедлайни", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (upcoming.isEmpty()) {
            Text("Найближчих дедлайнів немає.")
        } else {
            upcoming.forEach { TaskRow(it, showDate = true) }
        }
    }
}

@Composable
private fun TaskRow(task: Task, showDate: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(Priority.color(task.priority), CircleShape)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(task.title, fontWeight = FontWeight.Medium)
            Text(
                text = if (showDate) Formatters.dateTime(task.dueDate)
                else "до " + Formatters.time(task.dueDate),
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (task.status == Status.COMPLETED) {
            Text("✓", color = MaterialTheme.colorScheme.primary)
        }
    }
}
