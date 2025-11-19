package com.estudiante.taskmasterapp.data.models

/**
 * Respuesta genérica del API para operaciones que devuelven listas
 */
data class ApiListResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val count: Int,
    val data: List<T>
)

/**
 * Respuesta genérica del API para operaciones que devuelven un solo item
 */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T
)