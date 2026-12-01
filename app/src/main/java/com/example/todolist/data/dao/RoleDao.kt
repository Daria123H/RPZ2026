package com.example.todolist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.todolist.data.entity.Role

@Dao
interface RoleDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(roles: List<Role>)

    @Query("SELECT * FROM roles WHERE id = :roleId")
    suspend fun getById(roleId: Int): Role?
}
