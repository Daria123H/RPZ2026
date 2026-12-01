package com.example.todolist

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.data.entity.Task
import com.example.todolist.data.entity.User
import com.example.todolist.ui.screens.AdminScreen
import com.example.todolist.ui.screens.HomeScreen
import com.example.todolist.ui.screens.LoginScreen
import com.example.todolist.ui.screens.ProfileScreen
import com.example.todolist.ui.screens.RegisterScreen
import com.example.todolist.ui.screens.StatsScreen
import com.example.todolist.ui.screens.TaskEditScreen
import com.example.todolist.ui.screens.TasksScreen
import com.example.todolist.ui.theme.ToDoListTheme
import com.example.todolist.viewmodel.AdminViewModel
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.StatsViewModel
import com.example.todolist.viewmodel.TaskViewModel
import com.example.todolist.viewmodel.viewModelFactory

class MainActivity : ComponentActivity() {

    private val container by lazy { AppContainer(applicationContext) }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermission()

        setContent {
            ToDoListTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot(container)
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** Корінь додатка: авторизація або основний інтерфейс. */
@Composable
fun AppRoot(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            AuthViewModel(
                container.userRepository,
                container.taskRepository,
                container.session
            )
        }
    )

    val user = authViewModel.currentUser
    var showRegister by remember { mutableStateOf(false) }

    when {
        authViewModel.isRestoring -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        user == null -> {
            if (showRegister) {
                RegisterScreen(
                    error = authViewModel.error,
                    isLoading = authViewModel.isLoading,
                    onRegister = authViewModel::register,
                    onGoLogin = {
                        authViewModel.clearError()
                        showRegister = false
                    }
                )
            } else {
                LoginScreen(
                    error = authViewModel.error,
                    isLoading = authViewModel.isLoading,
                    onLogin = authViewModel::login,
                    onGoRegister = {
                        authViewModel.clearError()
                        showRegister = true
                    }
                )
            }
        }

        else -> MainApp(
            user = user,
            isAdmin = authViewModel.isAdmin,
            container = container,
            onLogout = authViewModel::logout
        )
    }
}

private data class NavItem(val title: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    user: User,
    isAdmin: Boolean,
    container: AppContainer,
    onLogout: () -> Unit
) {
    val taskViewModel: TaskViewModel = viewModel(
        key = "tasks_${user.id}",
        factory = viewModelFactory { TaskViewModel(container.taskRepository, user.id) }
    )
    val statsViewModel: StatsViewModel = viewModel(
        key = "stats_${user.id}",
        factory = viewModelFactory { StatsViewModel(container.taskRepository, user.id) }
    )
    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_${user.id}",
        factory = viewModelFactory { AdminViewModel(container.userRepository) }
    )

    val navItems = listOf(
        NavItem("Головна", Icons.Default.Home),
        NavItem("Завдання", Icons.Default.Checklist),
        NavItem("Статистика", Icons.Default.BarChart),
        NavItem("Мій профіль", Icons.Default.Person)
    )

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var showAdmin by remember { mutableStateOf(false) }

    val categories by taskViewModel.categories.collectAsState()

    BackHandler(enabled = showEditor || showAdmin) {
        showEditor = false
        editingTask = null
        showAdmin = false
    }

    val fullScreenMode = showEditor || showAdmin

    Scaffold(
        topBar = {
            if (!fullScreenMode) {
                TopAppBar(title = { Text(navItems[selectedTab].title) })
            }
        },
        floatingActionButton = {
            if (!fullScreenMode && (selectedTab == 0 || selectedTab == 1)) {
                FloatingActionButton(onClick = {
                    editingTask = null
                    showEditor = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Нове завдання")
                }
            }
        },
        bottomBar = {
            if (!fullScreenMode) {
                NavigationBar {
                    navItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                showEditor -> TaskEditScreen(
                    task = editingTask,
                    categories = categories,
                    hasReminder = { id -> taskViewModel.hasReminder(id) },
                    onSave = { title, description, dueDate, priority, categoryId, remind ->
                        taskViewModel.saveTask(
                            existing = editingTask,
                            title = title,
                            description = description,
                            dueDate = dueDate,
                            priority = priority,
                            categoryId = categoryId,
                            remind = remind
                        )
                        showEditor = false
                        editingTask = null
                    },
                    onCancel = {
                        showEditor = false
                        editingTask = null
                    }
                )

                showAdmin -> AdminScreen(
                    viewModel = adminViewModel,
                    currentUserId = user.id,
                    onBack = { showAdmin = false }
                )

                else -> when (selectedTab) {
                    0 -> HomeScreen(user, taskViewModel)
                    1 -> TasksScreen(
                        viewModel = taskViewModel,
                        onEdit = {
                            editingTask = it
                            showEditor = true
                        }
                    )
                    2 -> StatsScreen(statsViewModel)
                    else -> ProfileScreen(
                        user = user,
                        isAdmin = isAdmin,
                        onOpenAdmin = { showAdmin = true },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
