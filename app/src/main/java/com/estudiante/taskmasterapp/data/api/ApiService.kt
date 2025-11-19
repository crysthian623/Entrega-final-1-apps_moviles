package com.estudiante.taskmasterapp.data.api

import com.estudiante.taskmasterapp.data.models.Task
import com.estudiante.taskmasterapp.data.models.Note
import com.estudiante.taskmasterapp.data.models.User
import com.estudiante.taskmasterapp.data.models.ApiResponse
import com.estudiante.taskmasterapp.data.models.ApiListResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== AUTENTICACIÓN ====================
    @POST("auth/register")
    suspend fun registerUser(@Body user: User): Response<ApiResponse<User>>

    @POST("auth/login")
    suspend fun loginUser(@Body credentials: LoginRequest): Response<ApiResponse<User>>

    // ==================== TAREAS ====================
    @GET("tasks")
    suspend fun getTasks(@Query("userId") userId: String): Response<ApiListResponse<Task>>

    @POST("tasks")
    suspend fun createTask(@Body task: Task): Response<ApiResponse<Task>>

    @PUT("tasks/{id}")
    suspend fun updateTask(@Path("id") id: String, @Body task: Task): Response<ApiResponse<Task>>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String, @Query("userId") userId: String): Response<Void>

    // ==================== NOTAS ====================
    @GET("notes")
    suspend fun getNotes(@Query("userId") userId: String): Response<ApiListResponse<Note>>

    @POST("notes")
    suspend fun createNote(@Body note: Note): Response<ApiResponse<Note>>

    @PUT("notes/{id}")
    suspend fun updateNote(@Path("id") id: String, @Body note: Note): Response<ApiResponse<Note>>

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: String, @Query("userId") userId: String): Response<Void>
}

data class LoginRequest(
    val email: String,
    val password: String
)