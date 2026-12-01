package com.example.todolist.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roles")
data class Role(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String
)

/** Ідентифікатори ролей, що створюються при першому запуску. */
object Roles {
    const val USER_ID = 1
    const val ADMIN_ID = 2
}
