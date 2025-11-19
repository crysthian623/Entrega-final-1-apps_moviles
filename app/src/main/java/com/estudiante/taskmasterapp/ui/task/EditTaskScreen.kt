package com.estudiante.taskmasterapp.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.estudiante.taskmasterapp.data.models.Task
import com.estudiante.taskmasterapp.data.models.Priority
import com.estudiante.taskmasterapp.data.repository.TaskRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    navController: NavController,
    taskId: String?
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val repository = remember { TaskRepository() }
    val coroutineScope = rememberCoroutineScope()

    var currentTask by remember { mutableStateOf<Task?>(null) }

    // Cargar tarea al iniciar
    LaunchedEffect(taskId) {
        if (taskId.isNullOrEmpty()) {
            errorMessage = "ID de tarea no válido"
            isLoading = false
            return@LaunchedEffect
        }

        try {
            isLoading = true
            errorMessage = ""
            
            val result = repository.getTasks()
            
            if (result.isSuccess) {
                val tasksList = result.getOrNull() ?: emptyList()
                val task = tasksList.find { it.id == taskId }
                
                if (task != null) {
                    currentTask = task
                    title = task.title ?: ""
                    description = task.description ?: ""
                    dueDate = task.dueDate ?: ""
                    priority = task.priority
                    isLoading = false
                } else {
                    errorMessage = "Tarea no encontrada con ID: $taskId"
                    isLoading = false
                }
            } else {
                val exception = result.exceptionOrNull()
                errorMessage = exception?.message ?: "Error al cargar tarea"
                isLoading = false
            }
        } catch (e: Throwable) {
            errorMessage = "Error inesperado: ${e.message ?: "Error desconocido"}"
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Editar Tarea") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        enabled = !isDeleting
                    ) {
                        if (isDeleting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (title.isEmpty()) {
                        errorMessage = "El título es obligatorio"
                        return@ExtendedFloatingActionButton
                    }

                    isSaving = true
                    errorMessage = ""

                    coroutineScope.launch {
                        try {
                            if (taskId != null && currentTask != null) {
                                val updatedTask = currentTask!!.copy(
                                    title = title,
                                    description = description,
                                    dueDate = dueDate,
                                    priority = priority
                                )

                                val result = repository.updateTask(updatedTask)
                                isSaving = false

                                if (result.isSuccess) {
                                    navController.popBackStack()
                                } else {
                                    errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar tarea"
                                }
                            } else {
                                isSaving = false
                                errorMessage = "Error: No se pudo cargar la tarea"
                            }
                        } catch (e: Exception) {
                            isSaving = false
                            errorMessage = "Error inesperado: ${e.message ?: "Error desconocido"}"
                        }
                    }
                },
                icon = {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("✓")
                    }
                },
                text = {
                    if (isSaving) {
                        Text("Guardando...")
                    } else {
                        Text("Guardar Cambios")
                    }
                },
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            errorMessage.isNotEmpty() && currentTask == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = { navController.popBackStack() }) {
                            Text("Volver")
                        }
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    // Mostrar mensaje de error
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        )
                    }

                // Campo de título
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = ""
                    },
                    label = { Text("Título de la tarea *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true,
                    isError = errorMessage.isNotEmpty()
                )

                // Campo de descripción
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción (opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .height(120.dp),
                    singleLine = false,
                    maxLines = 4
                )

                // Campo de fecha
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Fecha límite (opcional)") },
                    placeholder = { Text("Ej: 2024-12-31") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                // Selector de prioridad
                Text(
                    text = "Prioridad:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = priority == Priority.LOW,
                        onClick = { priority = Priority.LOW },
                        label = { Text("Baja") }
                    )

                    FilterChip(
                        selected = priority == Priority.MEDIUM,
                        onClick = { priority = Priority.MEDIUM },
                        label = { Text("Media") }
                    )

                    FilterChip(
                        selected = priority == Priority.HIGH,
                        onClick = { priority = Priority.HIGH },
                        label = { Text("Alta") }
                    )
                }
            }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Tarea") },
            text = { Text("¿Estás seguro de que deseas eliminar esta tarea? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        isDeleting = true
                        coroutineScope.launch {
                            try {
                                if (taskId != null && taskId.isNotEmpty()) {
                                    val result = repository.deleteTask(taskId)
                                    isDeleting = false
                                    if (result.isSuccess) {
                                        navController.popBackStack()
                                    } else {
                                        errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar tarea"
                                    }
                                } else {
                                    isDeleting = false
                                    errorMessage = "ID de tarea no válido"
                                }
                            } catch (e: Exception) {
                                isDeleting = false
                                errorMessage = "Error inesperado: ${e.message ?: "Error desconocido"}"
                            }
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

