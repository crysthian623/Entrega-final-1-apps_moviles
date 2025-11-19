package com.estudiante.taskmasterapp.ui.notes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.estudiante.taskmasterapp.data.models.Note
import com.estudiante.taskmasterapp.data.repository.TaskRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNoteScreen(
    navController: NavController,
    noteId: String?
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val repository = remember { TaskRepository() }
    val coroutineScope = rememberCoroutineScope()

    var currentNote by remember { mutableStateOf<Note?>(null) }

    // Cargar nota al iniciar
    LaunchedEffect(noteId) {
        if (noteId.isNullOrEmpty()) {
            errorMessage = "ID de nota no válido"
            isLoading = false
            return@LaunchedEffect
        }

        try {
            isLoading = true
            errorMessage = ""
            
            val result = repository.getNotes()
            
            if (result.isSuccess) {
                val notesList = result.getOrNull() ?: emptyList()
                val note = notesList.find { it.id == noteId }
                
                if (note != null) {
                    currentNote = note
                    title = note.title ?: ""
                    content = note.content ?: ""
                    category = note.category ?: "General"
                    isLoading = false
                } else {
                    errorMessage = "Nota no encontrada con ID: $noteId"
                    isLoading = false
                }
            } else {
                val exception = result.exceptionOrNull()
                errorMessage = exception?.message ?: "Error al cargar nota"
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
                title = { Text("Editar Nota") },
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
                            if (noteId != null && currentNote != null) {
                                val updatedNote = currentNote!!.copy(
                                    title = title,
                                    content = content,
                                    category = category
                                )

                                val result = repository.updateNote(updatedNote)
                                isSaving = false

                                if (result.isSuccess) {
                                    navController.popBackStack()
                                } else {
                                    errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar nota"
                                }
                            } else {
                                isSaving = false
                                errorMessage = "Error: No se pudo cargar la nota"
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
            errorMessage.isNotEmpty() && currentNote == null -> {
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
            }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Nota") },
            text = { Text("¿Estás seguro de que deseas eliminar esta nota? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        isDeleting = true
                        coroutineScope.launch {
                            try {
                                if (noteId != null && noteId.isNotEmpty()) {
                                    val result = repository.deleteNote(noteId)
                                    isDeleting = false
                                    if (result.isSuccess) {
                                        navController.popBackStack()
                                    } else {
                                        errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar nota"
                                    }
                                } else {
                                    isDeleting = false
                                    errorMessage = "ID de nota no válido"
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

