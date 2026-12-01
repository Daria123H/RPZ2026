package com.example.todolist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todolist.data.entity.Roles
import com.example.todolist.data.entity.User
import com.example.todolist.util.Formatters
import com.example.todolist.viewmodel.AdminViewModel

/** Адмін-панель: перегляд облікових записів, блокування та видалення. */
@Composable
fun AdminScreen(
    viewModel: AdminViewModel,
    currentUserId: Int,
    onBack: () -> Unit
) {
    val users by viewModel.users.collectAsState()
    var userToDelete by remember { mutableStateOf<User?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Адмін-панель",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onBack) { Text("Назад") }
        }

        Text("Користувачів: ${users.size}", modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn {
            items(items = users, key = { it.id }) { user ->
                val isAdminUser = user.roleId == Roles.ADMIN_ID
                val canManage = !isAdminUser && user.id != currentUserId

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(user.username, fontWeight = FontWeight.Bold)
                        Text(user.email, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${if (isAdminUser) "Адміністратор" else "Користувач"} · " +
                                    "реєстрація ${Formatters.date(user.registrationDate)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (user.isBlocked) {
                            Text(
                                "Заблоковано",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (canManage) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { viewModel.setBlocked(user, !user.isBlocked) }) {
                                    Text(if (user.isBlocked) "Розблокувати" else "Заблокувати")
                                }
                                TextButton(onClick = { userToDelete = user }) {
                                    Text("Видалити")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    userToDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Видалити обліковий запис?") },
            text = { Text("Користувача ${user.username} та всі його завдання буде видалено.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteUser(user)
                    userToDelete = null
                }) { Text("Видалити") }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) { Text("Скасувати") }
            }
        )
    }
}
