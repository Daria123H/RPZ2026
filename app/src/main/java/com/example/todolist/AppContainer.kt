package com.example.todolist

import android.content.Context
import com.example.todolist.data.database.DatabaseProvider
import com.example.todolist.data.repository.TaskRepository
import com.example.todolist.data.repository.UserRepository
import com.example.todolist.reminder.ReminderScheduler
import com.example.todolist.util.SessionManager

/** Простий контейнер залежностей (ручний DI). */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database = DatabaseProvider.getDatabase(appContext)

    val session = SessionManager(appContext)
    val scheduler = ReminderScheduler(appContext)

    val userRepository = UserRepository(database.userDao(), database.roleDao())

    val taskRepository = TaskRepository(
        database.taskDao(),
        database.categoryDao(),
        database.reminderDao(),
        scheduler
    )
}
