package com.estudiante.taskmasterapp.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.estudiante.taskmasterapp.data.models.Task
import com.estudiante.taskmasterapp.data.models.Priority
import com.estudiante.taskmasterapp.data.repository.TaskRepository
import com.estudiante.taskmasterapp.ui.navigation.Routes

// ✅ SOLUCIÓN: Agregar la anotación aquí
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(navController: NavController) {
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCompleted by remember { mutableStateOf(true) }
    var priorityFilter by remember { mutableStateOf<Priority?>(null) }

    val repository = remember { TaskRepository() }
    val coroutineScope = rememberCoroutineScope()

    // Función para cargar tareas
    fun loadTasks() {
        coroutineScope.launch {
            val result = repository.getTasks()
            isLoading = false

            if (result.isSuccess) {
                tasks = result.getOrNull() ?: emptyList()
            } else {
                errorMessage = result.exceptionOrNull()?.message
            }
        }
    }

    // FUNCIÓN PARA MARCAR TAREA COMO COMPLETADA/PENDIENTE
    fun toggleTaskCompletion(taskId: String, completed: Boolean) {
        coroutineScope.launch {
            // Actualización optimista (cambiar UI inmediatamente)
            tasks = tasks.map { task ->
                if (task.id == taskId) task.copy(completed = completed) else task
            }

            // Llamar al API
            val result = repository.toggleTaskCompletion(taskId, completed)
            if (result.isFailure) {
                // Revertir si hay error
                loadTasks() // Recargar datos reales
                errorMessage = "Error al actualizar tarea"
            }
        }
    }

    // FUNCIÓN PARA ELIMINAR TAREA
    fun deleteTask(taskId: String) {
        coroutineScope.launch {
            // Actualización optimista
            val taskToDelete = tasks.find { it.id == taskId }
            tasks = tasks.filter { it.id != taskId }

            // Llamar al API
            val result = repository.deleteTask(taskId)
            if (result.isFailure) {
                // Revertir si hay error
                if (taskToDelete != null) {
                    tasks = tasks + taskToDelete
                }
                loadTasks() // Recargar datos reales
                errorMessage = "Error al eliminar tarea"
            }
        }
    }

    // Cargar tareas al iniciar
    LaunchedEffect(Unit) {
        loadTasks()
    }

    // Filtrar tareas
    val filteredTasks = remember(tasks, searchQuery, showCompleted, priorityFilter) {
        tasks.filter { task ->
            val matchesSearch = searchQuery.isEmpty() || 
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.description.contains(searchQuery, ignoreCase = true)
            val matchesCompleted = showCompleted || !task.completed
            val matchesPriority = priorityFilter == null || task.priority == priorityFilter
            matchesSearch && matchesCompleted && matchesPriority
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Tareas") }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = false,
                    onClick = { navController.navigate(Routes.DASHBOARD) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Tareas") },
                    label = { Text("Tareas") },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Notas") },
                    label = { Text("Notas") },
                    selected = false,
                    onClick = { navController.navigate(Routes.NOTES) }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Routes.CREATE_TASK)
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar tarea")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (errorMessage != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error al cargar tareas")
                        Text(errorMessage ?: "Error desconocido")
                        Button(
                            onClick = { loadTasks() },
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            } else if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No hay tareas")
                        Text("Toca el + para crear tu primera tarea")
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Barra de búsqueda y filtros
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Buscar tareas...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = showCompleted,
                                onClick = { showCompleted = !showCompleted },
                                label = { Text(if (showCompleted) "Mostrar todas" else "Solo pendientes") }
                            )
                            FilterChip(
                                selected = priorityFilter == null,
                                onClick = { priorityFilter = null },
                                label = { Text("Todas") }
                            )
                            FilterChip(
                                selected = priorityFilter == Priority.HIGH,
                                onClick = { priorityFilter = if (priorityFilter == Priority.HIGH) null else Priority.HIGH },
                                label = { Text("Alta") }
                            )
                            FilterChip(
                                selected = priorityFilter == Priority.MEDIUM,
                                onClick = { priorityFilter = if (priorityFilter == Priority.MEDIUM) null else Priority.MEDIUM },
                                label = { Text("Media") }
                            )
                            FilterChip(
                                selected = priorityFilter == Priority.LOW,
                                onClick = { priorityFilter = if (priorityFilter == Priority.LOW) null else Priority.LOW },
                                label = { Text("Baja") }
                            )
                        }
                    }

                    // LISTA CON TAREAS FILTRADAS
                    if (filteredTasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No hay tareas que coincidan")
                                Text("Intenta con otros filtros")
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredTasks) { task ->
                                TaskItem(
                                    task = task,
                                    onToggleComplete = { taskId, completed ->
                                        toggleTaskCompletion(taskId, completed)
                                    },
                                    onEdit = { task ->
                                        val route = Routes.editTaskRoute(task.id)
                                        navController.navigate(route)
                                    },
                                    onDelete = { taskId ->
                                        deleteTask(taskId)
                                    }
                                )
                            }

                            // CONTADOR DE TAREAS COMPLETADAS
                            item {
                                val completedCount = tasks.count { it.completed }
                                if (completedCount > 0) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "✅ $completedCount de ${tasks.size} tareas completadas",
                                            modifier = Modifier.padding(12.dp),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ✅ SOLUCIÓN: Agregar también aquí si es necesario
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: Task,
    onToggleComplete: (String, Boolean) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CHECKBOX INTERACTIVO
            Checkbox(
                checked = task.completed,
                onCheckedChange = { isChecked ->
                    onToggleComplete(task.id, isChecked)
                }
            )

            // Información de la tarea
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.completed) TextDecoration.LineThrough
                    else TextDecoration.None,
                    color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )

                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                // Prioridad y estado
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Prioridad
                    Text(
                        text = when (task.priority) {
                            Priority.HIGH -> "🔥 Alta"
                            Priority.MEDIUM -> "⚡ Media"
                            Priority.LOW -> "💤 Baja"
                            else -> "💤 Baja"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when (task.priority) {
                            Priority.HIGH -> MaterialTheme.colorScheme.error
                            Priority.MEDIUM -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    // Fecha
                    if (task.dueDate.isNotEmpty()) {
                        Text(
                            text = "📅 ${task.dueDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Botón de editar
            IconButton(
                onClick = { onEdit(task) }
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Botón de eliminar
            IconButton(
                onClick = { onDelete(task.id) }
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}