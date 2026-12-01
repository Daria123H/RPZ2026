package com.example.todolist.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.entity.Roles
import com.example.todolist.data.entity.User
import com.example.todolist.data.repository.AuthResult
import com.example.todolist.data.repository.TaskRepository
import com.example.todolist.data.repository.UserRepository
import com.example.todolist.util.SessionManager
import kotlinx.coroutines.launch

class AuthViewModel(
    private val userRepository: UserRepository,
    private val taskRepository: TaskRepository,
    private val session: SessionManager
) : ViewModel() {

    var currentUser by mutableStateOf<User?>(null)
        private set

    var isRestoring by mutableStateOf(true)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    val isAdmin: Boolean
        get() = currentUser?.roleId == Roles.ADMIN_ID

    init {
        viewModelScope.launch {
            userRepository.ensureSeedData()
            val savedId = session.userId
            if (savedId != SessionManager.NO_USER) {
                val user = userRepository.getUser(savedId)
                if (user != null && !user.isBlocked) {
                    currentUser = user
                } else {
                    session.clear()
                }
            }
            isRestoring = false
        }
    }

    fun clearError() {
        error = null
    }

    fun login(email: String, password: String) {
        val mail = email.trim().lowercase()
        if (mail.isEmpty() || password.isEmpty()) {
            error = "Введіть електронну адресу та пароль"
            return
        }
        viewModelScope.launch {
            isLoading = true
            when (val result = userRepository.login(mail, password)) {
                is AuthResult.Success -> finishLogin(result.user)
                is AuthResult.Error -> error = result.message
            }
            isLoading = false
        }
    }

    fun register(username: String, email: String, password: String, repeatPassword: String) {
        val name = username.trim()
        val mail = email.trim().lowercase()

        val validationError = when {
            name.isEmpty() -> "Введіть ім'я користувача"
            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> "Некоректна електронна адреса"
            password.length < 8 || password.none { it.isDigit() } || password.none { it.isLetter() } ->
                "Пароль має містити мінімум 8 символів, принаймні одну цифру та одну літеру"
            password != repeatPassword -> "Паролі не збігаються"
            else -> null
        }
        if (validationError != null) {
            error = validationError
            return
        }

        viewModelScope.launch {
            isLoading = true
            when (val result = userRepository.register(name, mail, password)) {
                is AuthResult.Success -> finishLogin(result.user)
                is AuthResult.Error -> error = result.message
            }
            isLoading = false
        }
    }

    fun logout() {
        session.clear()
        currentUser = null
        error = null
    }

    private suspend fun finishLogin(user: User) {
        taskRepository.ensureDefaultCategories(user.id)
        session.save(user.id)
        error = null
        currentUser = user
    }
}
