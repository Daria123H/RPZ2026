package com.example.todolist.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.todolist.data.dao.CategoryDao
import com.example.todolist.data.dao.ReminderDao
import com.example.todolist.data.dao.RoleDao
import com.example.todolist.data.dao.TaskDao
import com.example.todolist.data.dao.UserDao
import com.example.todolist.data.entity.Category
import com.example.todolist.data.entity.Reminder
import com.example.todolist.data.entity.Role
import com.example.todolist.data.entity.Task
import com.example.todolist.data.entity.User

@Database(
    entities = [
        Role::class,
        User::class,
        Category::class,
        Task::class,
        Reminder::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun roleDao(): RoleDao

    abstract fun userDao(): UserDao

    abstract fun categoryDao(): CategoryDao

    abstract fun taskDao(): TaskDao

    abstract fun reminderDao(): ReminderDao
}
