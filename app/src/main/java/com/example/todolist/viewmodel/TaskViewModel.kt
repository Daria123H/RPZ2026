package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.entity.Category
import com.example.todolist.data.entity.Task
import com.example.todolist.data.repository.TaskRepository
import com.example.todolist.util.Status
import com.example.todolist.util.effectiveStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String) {
    ALL("Усі"),
    ACTIVE("Активні"),
    COMPLETED("Виконані"),
    OVERDUE("Прострочені")
}

class TaskViewModel(
    private val repository: TaskRepository,
    private val userId: Int
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _categoryFilter = MutableStateFlow<Int?>(null)
    val categoryFilter: StateFlow<Int?> = _categoryFilter.asStateFlow()

    private val _priorityFilter = MutableStateFlow<Int?>(null)
    val priorityFilter: StateFlow<Int?> = _priorityFilter.asStateFlow()

    private val _statusFilter = MutableStateFlow(StatusFilter.ALL)
    val statusFilter: StateFlow<StatusFilter> = _statusFilter.asStateFlow()

    val categories: StateFlow<List<Category>> = repository.observeCategories(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allTasks: StateFlow<List<Task>> = repository.observeTasks(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Завдання після пошуку та фільтрації, відсортовані за терміном виконання. */
    val filteredTasks: StateFlow<List<Task>> = combine(
        allTasks, _query, _categoryFilter, _priorityFilter, _statusFilter
    ) { tasks, query, categoryId, priority, statusFilter ->
        val now = System.currentTimeMillis()
        val q = query.trim()
        tasks.filter { task ->
            val matchesQuery = q.isEmpty() || task.title.contains(q, ignoreCase = true)
            val matchesCategory = categoryId == null || task.categoryId == categoryId
            val matchesPriority = priority == null || task.priority == priority
            val matchesStatus = when (statusFilter) {
                StatusFilter.ALL -> true
                StatusFilter.ACTIVE -> task.effectiveStatus(now) == Status.ACTIVE
                StatusFilter.COMPLETED -> task.effectiveStatus(now) == Status.COMPLETED
                StatusFilter.OVERDUE -> task.effectiveStatus(now) == Status.OVERDUE
            }
            matchesQuery && matchesCategory && matchesPriority && matchesStatus
        }.sortedBy { it.dueDate }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        // кожну хвилину оновлюємо статус «прострочено» у базі даних
        viewModelScope.launch {
            while (isActive) {
                repository.refreshOverdue(userId)
                delay(60_000)
            }
        }
    }

    fun setQuery(value: String) {
        _query.value = value
    }

    fun setCategoryFilter(categoryId: Int?) {
        _categoryFilter.value = categoryId
    }

    fun setPriorityFilter(priority: Int?) {
        _priorityFilter.value = priority
    }

    fun setStatusFilter(filter: StatusFilter) {
        _statusFilter.value = filter
    }

    fun saveTask(
        existing: Task?,
        title: String,
        description: String,
        dueDate: Long,
        priority: Int,
        categoryId: Int?,
        remind: Boolean
    ) {
        viewModelScope.launch {
            repository.saveTask(
                existing = existing,
                userId = userId,
                title = title.trim(),
                description = description.trim(),
                dueDate = dueDate,
                priority = priority,
                categoryId = categoryId,
                remind = remind
            )
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun toggleCompleted(task: Task) {
        viewModelScope.launch {
            repository.setCompleted(task, task.status != Status.COMPLETED)
        }
    }

    suspend fun hasReminder(taskId: Int): Boolean = repository.hasReminder(taskId)

    fun addCategory(name: String, color: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addCategory(userId, name.trim(), color) }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch { repository.deleteCategory(category) }
    }
}
