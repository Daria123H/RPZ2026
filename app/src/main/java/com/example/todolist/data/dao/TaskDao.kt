package com.example.todolist.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.todolist.data.entity.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getById(taskId: Int): Task?

    /** Усі завдання користувача, відсортовані за терміном виконання. */
    @Query("SELECT * FROM tasks WHERE user_id = :userId ORDER BY due_date ASC")
    fun getTasksByUser(userId: Int): Flow<List<Task>>

    /** Позначає активні завдання з простроченим терміном як прострочені (status = 2). */
    @Query(
        "UPDATE tasks SET status = 2 " +
                "WHERE user_id = :userId AND status = 0 AND due_date < :now"
    )
    suspend fun markOverdue(userId: Int, now: Long)
}
