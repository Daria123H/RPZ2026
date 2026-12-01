package com.example.todolist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.todolist.data.entity.Reminder

@Dao
interface ReminderDao {

    @Insert
    suspend fun insertReminder(reminder: Reminder): Long

    @Query("SELECT * FROM reminders WHERE task_id = :taskId")
    suspend fun getByTask(taskId: Int): List<Reminder>

    @Query("DELETE FROM reminders WHERE task_id = :taskId")
    suspend fun deleteByTask(taskId: Int)
}
