package com.estudiante.taskmasterapp.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.estudiante.taskmasterapp.data.models.Task
import com.estudiante.taskmasterapp.data.models.Note
import com.estudiante.taskmasterapp.data.models.Priority
import com.estudiante.taskmasterapp.data.repository.TaskRepository
import com.estudiante.taskmasterapp.ui.navigation.Routes
import com.estudiante.taskmasterapp.utils.UserManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var notes by remember { mutableStateOf(emptyList<Note>()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") } // all, tasks, notes
    var priorityFilter by remember { mutableStateOf<String?>(null) } // null, HIGH, MEDIUM, LOW

    val repository = remember { TaskRepository() }
    val coroutineScope = rememberCoroutineScope()
    val currentUser = UserManager.getCurrentUser()

    // Función para cargar datos
    fun loadData() {
        coroutineScope.launch {
            isLoading = true
            val tasksResult = repository.getTasks()
            val notesResult = repository.getNotes()

            if (tasksResult.isSuccess) {
                tasks = tasksResult.getOrNull() ?: emptyList()
            }
            if (notesResult.isSuccess) {
                notes = notesResult.getOrNull() ?: emptyList()
            }
            isLoading = false
        }
    }

    // Cargar datos al iniciar
    LaunchedEffect(Unit) {
        loadData()
    }

    // Filtrar datos según búsqueda y filtros
    val filteredTasks = remember(tasks, searchQuery, selectedFilter, priorityFilter) {
        tasks.filter { task ->
            val matchesSearch = searchQuery.isEmpty() || 
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.description.contains(searchQuery, ignoreCase = true)
            val matchesFilter = selectedFilter == "all" || selectedFilter == "tasks"
            val matchesPriority = priorityFilter == null || task.priority.name == priorityFilter
            matchesSearch && matchesFilter && matchesPriority
        }
    }

    val filteredNotes = remember(notes, searchQuery, selectedFilter) {
        notes.filter { note ->
            val matchesSearch = searchQuery.isEmpty() || 
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
            val matchesFilter = selectedFilter == "all" || selectedFilter == "notes"
            matchesSearch && matchesFilter
        }
    }

    // Estadísticas
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.completed }
    val pendingTasks = totalTasks - completedTasks
    val highPriorityTasks = tasks.count { it.priority == Priority.HIGH && !it.completed }
    val totalNotes = notes.size

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(onClick = { 
                        UserManager.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Tareas") },
                    label = { Text("Tareas") },
                    selected = false,
                    onClick = { navController.navigate(Routes.TASKS) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Notas") },
                    label = { Text("Notas") },
                    selected = false,
                    onClick = { navController.navigate(Routes.NOTES) }
                )
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Saludo del usuario
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "¡Hola, ${currentUser?.name ?: "Usuario"}!",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Bienvenido a TaskMaster",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Estadísticas
                item {
                    Text(
                        text = "Estadísticas",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Tareas",
                            value = "$totalTasks",
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Completadas",
                            value = "$completedTasks",
                            icon = Icons.Default.Done,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = "Pendientes",
                            value = "$pendingTasks",
                            icon = Icons.Default.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Notas",
                            value = "$totalNotes",
                            icon = Icons.Default.Edit,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (highPriorityTasks > 0) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "⚠️ Tareas de Alta Prioridad",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "$highPriorityTasks tareas pendientes",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Button(
                                    onClick = { 
                                        navController.navigate(Routes.TASKS)
                                    }
                                ) {
                                    Text("Ver")
                                }
                            }
                        }
                    }
                }

                // Búsqueda y filtros
                item {
                    Text(
                        text = "Búsqueda y Filtros",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Buscar...") },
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
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == "all",
                            onClick = { selectedFilter = "all" },
                            label = { Text("Todo") }
                        )
                        FilterChip(
                            selected = selectedFilter == "tasks",
                            onClick = { selectedFilter = "tasks" },
                            label = { Text("Tareas") }
                        )
                        FilterChip(
                            selected = selectedFilter == "notes",
                            onClick = { selectedFilter = "notes" },
                            label = { Text("Notas") }
                        )
                    }
                }

                // Filtro de prioridad (solo para tareas)
                if (selectedFilter == "all" || selectedFilter == "tasks") {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Prioridad:",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            FilterChip(
                                selected = priorityFilter == null,
                                onClick = { priorityFilter = null },
                                label = { Text("Todas") }
                            )
                            FilterChip(
                                selected = priorityFilter == "HIGH",
                                onClick = { priorityFilter = if (priorityFilter == "HIGH") null else "HIGH" },
                                label = { Text("Alta") }
                            )
                            FilterChip(
                                selected = priorityFilter == "MEDIUM",
                                onClick = { priorityFilter = if (priorityFilter == "MEDIUM") null else "MEDIUM" },
                                label = { Text("Media") }
                            )
                            FilterChip(
                                selected = priorityFilter == "LOW",
                                onClick = { priorityFilter = if (priorityFilter == "LOW") null else "LOW" },
                                label = { Text("Baja") }
                            )
                        }
                    }
                }

                // Resultados de búsqueda
                if (searchQuery.isNotEmpty() || selectedFilter != "all" || priorityFilter != null) {
                    item {
                        Text(
                            text = "Resultados",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // Tareas filtradas
                    if (selectedFilter == "all" || selectedFilter == "tasks") {
                        items(filteredTasks) { task ->
                            TaskResultItem(
                                task = task,
                                onClick = {
                                    val route = Routes.editTaskRoute(task.id)
                                    navController.navigate(route)
                                }
                            )
                        }
                    }

                    // Notas filtradas
                    if (selectedFilter == "all" || selectedFilter == "notes") {
                        items(filteredNotes) { note ->
                            NoteResultItem(
                                note = note,
                                onClick = {
                                    val route = Routes.editNoteRoute(note.id)
                                    navController.navigate(route)
                                }
                            )
                        }
                    }

                    if (filteredTasks.isEmpty() && filteredNotes.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No se encontraron resultados",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Intenta con otros términos de búsqueda",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TaskResultItem(
    task: Task,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Tarea",
                tint = if (task.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            if (task.completed) {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = "Completada",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun NoteResultItem(
    note: Note,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Nota",
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (note.content.isNotEmpty()) {
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

