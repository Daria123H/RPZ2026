package com.example.todolist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import com.example.todolist.util.addTaskToCalendar
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.todolist.data.entity.Category
import com.example.todolist.data.entity.Task
import com.example.todolist.util.Formatters
import com.example.todolist.util.Priority
import com.example.todolist.util.Status
import com.example.todolist.util.effectiveStatus
import com.example.todolist.viewmodel.StatusFilter
import com.example.todolist.viewmodel.TaskViewModel

private val categoryPalette = listOf(
    "#3F51B5", "#FF9800", "#4CAF50", "#E91E63", "#009688", "#9C27B0", "#795548"
)

/** Екран списку завдань: пошук, фільтри, картки, згруповані за датою. */
@Composable
fun TasksScreen(
    viewModel: TaskViewModel,
    onEdit: (Task) -> Unit
) {
    val tasks by viewModel.filteredTasks.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val query by viewModel.query.collectAsState()
    val categoryFilter by viewModel.categoryFilter.collectAsState()
    val priorityFilter by viewModel.priorityFilter.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()

    var showCategories by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val grouped = remember(tasks) { tasks.groupBy { Formatters.date(it.dueDate) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::setQuery,
            placeholder = { Text("Пошук за назвою") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Очистити")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // Категорії
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = categoryFilter == null,
                onClick = { viewModel.setCategoryFilter(null) },
                label = { Text("Усі категорії") }
            )
            categories.forEach { category ->
                FilterChip(
                    selected = categoryFilter == category.id,
                    onClick = {
                        viewModel.setCategoryFilter(
                            if (categoryFilter == category.id) null else category.id
                        )
                    },
                    label = { Text(category.name) }
                )
            }
        }

        // Пріоритет
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = priorityFilter == null,
                onClick = { viewModel.setPriorityFilter(null) },
                label = { Text("Будь-який пріоритет") }
            )
            Priority.all.forEach { p ->
                FilterChip(
                    selected = priorityFilter == p,
                    onClick = {
                        viewModel.setPriorityFilter(if (priorityFilter == p) null else p)
                    },
                    label = { Text(Priority.label(p)) }
                )
            }
        }

        // Статус
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusFilter.values().forEach { filter ->
                FilterChip(
                    selected = statusFilter == filter,
                    onClick = { viewModel.setStatusFilter(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        TextButton(onClick = { showCategories = true }) {
            Text("Керувати категоріями")
        }

        if (tasks.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Завдань не знайдено")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                grouped.forEach { (date, dayTasks) ->
                    item(key = "header_$date") {
                        Text(
                            text = date,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }
                    items(items = dayTasks, key = { "task_${it.id}" }) { task ->
                        TaskCard(
                            task = task,
                            category = categoryMap[task.categoryId],
                            onToggle = { viewModel.toggleCompleted(task) },
                            onEdit = { onEdit(task) },
                            onDelete = { taskToDelete = task }
                        )
                    }
                }
                item { Spacer(Modifier.height(88.dp)) } // місце під плаваючу кнопку
            }
        }
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Видалити завдання?") },
            text = { Text("«${task.title}» буде видалено без можливості відновлення.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(task)
                    taskToDelete = null
                }) { Text("Видалити") }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Скасувати") }
            }
        )
    }

    if (showCategories) {
        CategoriesDialog(
            categories = categories,
            onAdd = { name ->
                val color = categoryPalette[categories.size % categoryPalette.size]
                viewModel.addCategory(name, color)
            },
            onDelete = viewModel::deleteCategory,
            onDismiss = { showCategories = false }
        )
    }
}

@Composable
private fun TaskCard(
    task: Task,
    category: Category?,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val status = task.effectiveStatus()
    val completed = status == Status.COMPLETED
    val overdue = status == Status.OVERDUE

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // кольорова смуга пріоритету
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(Priority.color(task.priority))
            )

            Checkbox(checked = completed, onCheckedChange = { onToggle() })

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (completed) TextDecoration.LineThrough else null
                )
                Text(
                    text = "${category?.name ?: "Без категорії"} · ${Priority.label(task.priority)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "до " + Formatters.time(task.dueDate) +
                            if (overdue) " · прострочено" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2
                    )
                }
            }

            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Редагувати")
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Видалити")
                }

                TextButton(
                    onClick = {
                        addTaskToCalendar(
                            context = context,
                            title = task.title,
                            description = task.description,
                            startTimeMillis = task.dueDate
                        )
                    }
                ) {
                    Text("Додати до календаря")
                }
            }
        }
    }
}

@Composable
private fun CategoriesDialog(
    categories: List<Category>,
    onAdd: (String) -> Unit,
    onDelete: (Category) -> Unit,
    onDismiss: () -> Unit
) {
    var newName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Категорії") },
        text = {
            Column {
                Column(
                    modifier = Modifier
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    categories.forEach { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(category.name, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDelete(category) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Видалити")
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Нова категорія") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (newName.isNotBlank()) {
                            onAdd(newName)
                            newName = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Додати")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрити") }
        }
    )
}
