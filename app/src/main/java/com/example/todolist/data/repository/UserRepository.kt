package com.example.todolist.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.todolist.data.dao.RoleDao
import com.example.todolist.data.dao.UserDao
import com.example.todolist.data.entity.Role
import com.example.todolist.data.entity.Roles
import com.example.todolist.data.entity.User
import com.example.todolist.util.PasswordHasher
import kotlinx.coroutines.flow.Flow

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Error(val message: String) : AuthResult
}

class UserRepository(
    private val userDao: UserDao,
    private val roleDao: RoleDao
) {

    /** Створює ролі та обліковий запис адміністратора при першому запуску. */
    suspend fun ensureSeedData() {
        roleDao.insertAll(
            listOf(
                Role(Roles.USER_ID, "USER", "Звичайний користувач"),
                Role(Roles.ADMIN_ID, "ADMIN", "Адміністратор")
            )
        )
        if (userDao.getByEmail(ADMIN_EMAIL) == null) {
            userDao.insertUser(
                User(
                    username = "Адміністратор",
                    email = ADMIN_EMAIL,
                    passwordHash = PasswordHasher.hash(ADMIN_PASSWORD),
                    roleId = Roles.ADMIN_ID
                )
            )
        }
    }

    suspend fun register(username: String, email: String, password: String): AuthResult {
        if (userDao.getByEmail(email) != null) {
            return AuthResult.Error("Електронну адресу вже зареєстровано в системі")
        }
        val user = User(
            username = username,
            email = email,
            passwordHash = PasswordHasher.hash(password)
        )
        return try {
            val id = userDao.insertUser(user)
            AuthResult.Success(user.copy(id = id.toInt()))
        } catch (e: SQLiteConstraintException) {
            AuthResult.Error("Електронну адресу вже зареєстровано в системі")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val user = userDao.getByEmail(email)
        if (user == null || !PasswordHasher.verify(password, user.passwordHash)) {
            return AuthResult.Error("Невірна електронна адреса або пароль")
        }
        if (user.isBlocked) {
            return AuthResult.Error("Обліковий запис заблоковано адміністратором")
        }
        return AuthResult.Success(user)
    }

    suspend fun getUser(id: Int): User? = userDao.getUserById(id)

    fun observeUsers(): Flow<List<User>> = userDao.getAllUsers()

    suspend fun setBlocked(userId: Int, blocked: Boolean) = userDao.setBlocked(userId, blocked)

    suspend fun deleteUser(userId: Int) = userDao.deleteUser(userId)

    companion object {
        const val ADMIN_EMAIL = "admin@todo.app"
        const val ADMIN_PASSWORD = "Admin12345"
    }
}
