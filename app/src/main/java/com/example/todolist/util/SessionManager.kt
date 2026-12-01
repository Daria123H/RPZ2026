package com.example.todolist.util

import android.content.Context

/** Зберігає ID поточного користувача, щоб не вводити пароль при кожному запуску. */
class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("session", Context.MODE_PRIVATE)

    val userId: Int
        get() = prefs.getInt(KEY_USER_ID, NO_USER)

    fun save(userId: Int) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_USER_ID).apply()
    }

    companion object {
        const val NO_USER = -1
        private const val KEY_USER_ID = "user_id"
    }
}
