package com.example.todolist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.entity.User
import com.example.todolist.data.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: UserRepository
) : ViewModel() {

    val users: StateFlow<List<User>> = repository.observeUsers()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setBlocked(user: User, blocked: Boolean) {
        viewModelScope.launch { repository.setBlocked(user.id, blocked) }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch { repository.deleteUser(user.id) }
    }
}
