package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.entity.Task
import com.example.todolist.data.repository.TaskRepository
import com.example.todolist.util.DAY_MILLIS
import com.example.todolist.util.Formatters
import com.example.todolist.util.Status
import com.example.todolist.util.effectiveStatus
import com.example.todolist.util.startOfDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DayCount(val label: String, val count: Int)

data class StatsUi(
    val total: Int = 0,
    val completed: Int = 0,
    val active: Int = 0,
    val overdue: Int = 0,
    val week: List<DayCount> = emptyList()
) {
    val completionPercentage: Int
        get() = if (total == 0) 0 else completed * 100 / total
}

class StatsViewModel(
    repository: TaskRepository,
    userId: Int
) : ViewModel() {

    val stats: StateFlow<StatsUi> = repository.observeTasks(userId)
        .map { compute(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StatsUi())

    private fun compute(tasks: List<Task>): StatsUi {
        val now = System.currentTimeMillis()
        val today = startOfDay(now)

        // кількість виконаних завдань за кожен із останніх 7 днів
        val week = (6 downTo 0).map { daysAgo ->
            val dayStart = today - daysAgo * DAY_MILLIS
            val dayEnd = dayStart + DAY_MILLIS
            val count = tasks.count { task ->
                val done = task.completedAt
                done != null && done >= dayStart && done < dayEnd
            }
            DayCount(Formatters.weekday(dayStart), count)
        }

        return StatsUi(
            total = tasks.size,
            completed = tasks.count { it.effectiveStatus(now) == Status.COMPLETED },
            active = tasks.count { it.effectiveStatus(now) == Status.ACTIVE },
            overdue = tasks.count { it.effectiveStatus(now) == Status.OVERDUE },
            week = week
        )
    }
}
