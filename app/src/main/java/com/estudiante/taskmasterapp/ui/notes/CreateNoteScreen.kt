package com.estudiante.taskmasterapp.ui.notes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.estudiante.taskmasterapp.data.models.Note
import com.estudiante.taskmasterapp.data.repository.TaskRepository
import com.estudiante.taskmasterapp.utils.UserManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNoteScreen(navController: NavController) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val repository = remember { TaskRepository() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nueva Nota") },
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
                        // Crear nueva nota
                        val newNote = Note(
                            title = title,
                            content = content,
                            category = category,
                            userId = UserManager.getUserId()
                        )

                        val result = repository.createNote(newNote)
                        isLoading = false

                        if (result.isSuccess) {
                            // Nota creada exitosamente
                            navController.popBackStack()
                        } else {
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al crear nota"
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
                        Text("Crear Nota")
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
                label = { Text("Título de la nota *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                isError = errorMessage.isNotEmpty()
            )

            // Campo de contenido
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Contenido (opcional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(200.dp),
                singleLine = false,
                maxLines = 10
            )

            // Campo de categoría
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Categoría") },
                placeholder = { Text("Ej: Trabajo, Personal, Ideas") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                singleLine = true
            )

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
                        text = "• Usa categorías para organizar tus notas",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Puedes escribir notas largas sin límite",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

