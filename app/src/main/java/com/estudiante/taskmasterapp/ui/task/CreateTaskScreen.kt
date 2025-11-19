package com.estudiante.taskmasterapp.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.estudiante.taskmasterapp.data.models.Task
import com.estudiante.taskmasterapp.data.models.Priority  // ✅ IMPORT CORRECTO
import com.estudiante.taskmasterapp.data.repository.TaskRepository
import com.estudiante.taskmasterapp.utils.UserManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(navController: NavController) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }  // ✅ USAR ENUM CORRECTO
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val repository = remember { TaskRepository() }
    val coroutineScope = rememberCoroutineScope()

    // ✅ VERSIÓN SIMPLIFICADA SIN SCAFFOLD STATE
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nueva Tarea") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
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

                    isLoading = true
                    errorMessage = ""

                    coroutineScope.launch {
                        // Crear nueva tarea
                        val newTask = Task(
                            title = title,
                            description = description,
                            dueDate = dueDate,
                            priority = priority,  // ✅ ENUM CORRECTO
                            userId = UserManager.getUserId()
                        )

                        val result = repository.createTask(newTask)
                        isLoading = false

                        if (result.isSuccess) {
                            // Tarea creada exitosamente
                            navController.popBackStack()
                        } else {
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al crear tarea"
                        }
                    }
                },
                icon = {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("✓")
                    }
                },
                text = {
                    if (isLoading) {
                        Text("Creando...")
                    } else {
                        Text("Crear Tarea")
                    }
                },
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { paddingValues ->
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
                // Botón Prioridad Baja
                FilterChip(
                    selected = priority == Priority.LOW,
                    onClick = { priority = Priority.LOW },
                    label = { Text("Baja") }
                )

                // Botón Prioridad Media
                FilterChip(
                    selected = priority == Priority.MEDIUM,
                    onClick = { priority = Priority.MEDIUM },
                    label = { Text("Media") }
                )

                // Botón Prioridad Alta
                FilterChip(
                    selected = priority == Priority.HIGH,
                    onClick = { priority = Priority.HIGH },
                    label = { Text("Alta") }
                )
            }

            // Información de ayuda
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "💡 Consejos:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "• El título es obligatorio",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Usa descripciones claras",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Establece fechas para recordatorios",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}