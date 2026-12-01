package com.example.todolist.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todolist.data.entity.Category
import com.example.todolist.data.entity.Task
import com.example.todolist.util.DAY_MILLIS
import com.example.todolist.util.Formatters
import com.example.todolist.util.Priority
import java.util.Calendar

/** Екран створення / редагування завдання. */
@Composable
fun TaskEditScreen(
    task: Task?,
    categories: List<Category>,
    hasReminder: suspend (taskId: Int) -> Boolean,
    onSave: (
        title: String,
        description: String,
        dueDate: Long,
        priority: Int,
        categoryId: Int?,
        remind: Boolean
    ) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(task?.title.orEmpty()) }
    var description by remember { mutableStateOf(task?.description.orEmpty()) }
    var dueDate by remember { mutableStateOf(task?.dueDate ?: (System.currentTimeMillis() + DAY_MILLIS)) }
    var priority by remember { mutableStateOf(task?.priority ?: Priority.MEDIUM) }
    var selectedCategoryId by remember { mutableStateOf(task?.categoryId) }
    var remind by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var categoryMenuOpen by remember { mutableStateOf(false) }

    // підвантажуємо стан нагадування для існуючого завдання
    LaunchedEffect(task?.id) {
        if (task != null) remind = hasReminder(task.id)
    }

    val effectiveCategoryId = selectedCategoryId ?: categories.firstOrNull()?.id
    val categoryName = categories.firstOrNull { it.id == effectiveCategoryId }?.name ?: "Без категорії"

    fun pickDateTime() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueDate }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val result = Calendar.getInstance().apply {
                            set(year, month, day, hour, minute, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        dueDate = result.timeInMillis
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp)
    ) {
        Text(
            text = if (task == null) "Нове завдання" else "Редагування завдання",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                titleError = false
            },
            label = { Text("Назва") },
            isError = titleError,
            supportingText = if (titleError) {
                { Text("Введіть назву завдання") }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Опис") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text("Термін виконання", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        OutlinedButton(onClick = { pickDateTime() }, modifier = Modifier.fillMaxWidth()) {
            Text(Formatters.dateTime(dueDate))
        }

        Spacer(Modifier.height(16.dp))

        Text("Категорія", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        Box {
            OutlinedButton(
                onClick = { categoryMenuOpen = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(categoryName)
            }
            DropdownMenu(
                expanded = categoryMenuOpen,
                onDismissRequest = { categoryMenuOpen = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            selectedCategoryId = category.id
                            categoryMenuOpen = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Пріоритет", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Priority.all.forEach { p ->
                FilterChip(
                    selected = priority == p,
                    onClick = { priority = p },
                    label = { Text(Priority.label(p)) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Нагадування")
                Text(
                    "Сповіщення за 15 хвилин до терміну",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = remind, onCheckedChange = { remind = it })
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else {
                    onSave(title, description, dueDate, priority, effectiveCategoryId, remind)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (task == null) "Зберегти завдання" else "Зберегти зміни")
        }

        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Скасувати")
        }
    }
}
