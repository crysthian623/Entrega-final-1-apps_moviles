package com.estudiante.taskmasterapp.data.repository

import com.estudiante.taskmasterapp.data.api.ApiService
import com.estudiante.taskmasterapp.data.api.RetrofitClient
import com.estudiante.taskmasterapp.data.models.Task
import com.estudiante.taskmasterapp.data.models.Note
import com.estudiante.taskmasterapp.data.models.User
import com.estudiante.taskmasterapp.utils.UserManager

class TaskRepository {
    private val apiService: ApiService = RetrofitClient.apiService

    // ==================== AUTENTICACIÓN ====================

    suspend fun registerUser(user: User): Result<User> {
        return try {
            val response = apiService.registerUser(user)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error en el registro: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val loginRequest = com.estudiante.taskmasterapp.data.api.LoginRequest(email, password)
            val response = apiService.loginUser(loginRequest)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Credenciales incorrectas: ${response.body()?.message ?: ""}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    // ==================== TAREAS ====================

    suspend fun getTasks(): Result<List<Task>> {
        return try {
            val userId = UserManager.getUserId()
            if (userId.isEmpty()) {
                return Result.failure(Exception("Usuario no autenticado"))
            }
            val response = apiService.getTasks(userId)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al obtener tareas: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun createTask(task: Task): Result<Task> {
        return try {
            val response = apiService.createTask(task)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al crear tarea: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun updateTask(task: Task): Result<Task> {
        return try {
            val userId = UserManager.getUserId()
            if (userId.isEmpty()) {
                return Result.failure(Exception("Usuario no autenticado"))
            }
            // Asegurar que el task tenga el userId correcto
            val taskWithUserId = task.copy(userId = userId)
            val response = apiService.updateTask(task.id, taskWithUserId)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al actualizar tarea: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            val userId = UserManager.getUserId()
            if (userId.isEmpty()) {
                return Result.failure(Exception("Usuario no autenticado"))
            }
            val response = apiService.deleteTask(taskId, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar tarea: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    // ==================== NOTAS ====================

    suspend fun getNotes(): Result<List<Note>> {
        return try {
            val userId = UserManager.getUserId()
            if (userId.isEmpty()) {
                return Result.failure(Exception("Usuario no autenticado"))
            }
            val response = apiService.getNotes(userId)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al obtener notas: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun createNote(note: Note): Result<Note> {
        return try {
            val response = apiService.createNote(note)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al crear nota: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun updateNote(note: Note): Result<Note> {
        return try {
            val userId = UserManager.getUserId()
            if (userId.isEmpty()) {
                return Result.failure(Exception("Usuario no autenticado"))
            }
            // Asegurar que la nota tenga el userId correcto
            val noteWithUserId = note.copy(userId = userId)
            val response = apiService.updateNote(note.id, noteWithUserId)
            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al actualizar nota: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        return try {
            val userId = UserManager.getUserId()
            if (userId.isEmpty()) {
                return Result.failure(Exception("Usuario no autenticado"))
            }
            val response = apiService.deleteNote(noteId, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar nota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }
    suspend fun toggleTaskCompletion(taskId: String, completed: Boolean): Result<Task> {
        return try {
            // Primero obtenemos la tarea actual
            val tasksResult = getTasks()
            if (tasksResult.isFailure) {
                return Result.failure(Exception("Error al obtener tarea"))
            }

            val currentTask = tasksResult.getOrNull()?.find { it.id == taskId }
            if (currentTask == null) {
                return Result.failure(Exception("Tarea no encontrada"))
            }

            // Actualizamos solo el campo completed
            val updatedTask = currentTask.copy(completed = completed)
            val response = apiService.updateTask(taskId, updatedTask)

            if (response.isSuccessful && response.body() != null && response.body()!!.success) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al actualizar tarea: ${response.body()?.message ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }
}