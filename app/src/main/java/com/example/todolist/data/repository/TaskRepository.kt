package com.example.todolist.data.repository

import com.example.todolist.data.dao.CategoryDao
import com.example.todolist.data.dao.ReminderDao
import com.example.todolist.data.dao.TaskDao
import com.example.todolist.data.entity.Category
import com.example.todolist.data.entity.Reminder
import com.example.todolist.data.entity.Task
import com.example.todolist.reminder.ReminderScheduler
import com.example.todolist.util.Status
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao,
    private val reminderDao: ReminderDao,
    private val scheduler: ReminderScheduler
) {

    fun observeTasks(userId: Int): Flow<List<Task>> = taskDao.getTasksByUser(userId)

    fun observeCategories(userId: Int): Flow<List<Category>> =
        categoryDao.getCategoriesByUser(userId)

    suspend fun refreshOverdue(userId: Int) {
        taskDao.markOverdue(userId, System.currentTimeMillis())
    }

    /** Початковий набір категорій для нового користувача. */
    suspend fun ensureDefaultCategories(userId: Int) {
        if (categoryDao.countByUser(userId) > 0) return
        listOf(
            "Навчання" to "#3F51B5",
            "Робота" to "#FF9800",
            "Дім" to "#4CAF50",
            "Особисте" to "#E91E63"
        ).forEach { (name, color) ->
            categoryDao.insertCategory(Category(name = name, color = color, userId = userId))
        }
    }

    suspend fun addCategory(userId: Int, name: String, color: String) {
        categoryDao.insertCategory(Category(name = name, color = color, userId = userId))
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    /**
     * Створює нове (existing == null) або оновлює завдання.
     * Якщо [remind] == true – створює запис Reminder і планує сповіщення через AlarmManager.
     */
    suspend fun saveTask(
        existing: Task?,
        userId: Int,
        title: String,
        description: String,
        dueDate: Long,
        priority: Int,
        categoryId: Int?,
        remind: Boolean
    ) {
        val now = System.currentTimeMillis()
        val completed = existing?.status == Status.COMPLETED
        val status = when {
            completed -> Status.COMPLETED
            dueDate < now -> Status.OVERDUE
            else -> Status.ACTIVE
        }

        val taskId: Int = if (existing == null) {
            taskDao.insertTask(
                Task(
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    priority = priority,
                    status = status,
                    categoryId = categoryId,
                    userId = userId
                )
            ).toInt()
        } else {
            taskDao.updateTask(
                existing.copy(
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    priority = priority,
                    status = status,
                    categoryId = categoryId
                )
            )
            existing.id
        }

        // перепланування нагадування
        scheduler.cancel(taskId)
        reminderDao.deleteByTask(taskId)
        if (remind && !completed) {
            val remindAt = computeRemindAt(dueDate, now)
            if (remindAt != null) {
                reminderDao.insertReminder(Reminder(taskId = taskId, remindAt = remindAt))
                scheduler.schedule(taskId, title, remindAt)
            }
        }
    }

    suspend fun hasReminder(taskId: Int): Boolean =
        reminderDao.getByTask(taskId).any { it.isActive }

    suspend fun deleteTask(task: Task) {
        scheduler.cancel(task.id)
        taskDao.deleteTask(task) // нагадування видаляються каскадно
    }

    suspend fun setCompleted(task: Task, completed: Boolean) {
        val now = System.currentTimeMillis()
        val newStatus = when {
            completed -> Status.COMPLETED
            task.dueDate < now -> Status.OVERDUE
            else -> Status.ACTIVE
        }
        taskDao.updateTask(
            task.copy(
                status = newStatus,
                completedAt = if (completed) now else null
            )
        )
        if (completed) {
            scheduler.cancel(task.id)
            reminderDao.deleteByTask(task.id)
        }
    }

    /** Нагадати за 15 хвилин до терміну (або за мить, якщо до терміну менше 15 хв). */
    private fun computeRemindAt(dueDate: Long, now: Long): Long? {
        if (dueDate <= now) return null
        val target = dueDate - 15 * 60 * 1000L
        return if (target > now) target else now + 5_000L
    }
}
