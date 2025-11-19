package com.estudiante.taskmasterapp.data.models

/**
 * Modelo de datos para representar una tarea en la aplicación
 * @property id Identificador único de la tarea
 * @property title Título de la tarea (obligatorio)
 * @property description Descripción opcional de la tarea
 * @property dueDate Fecha de vencimiento (opcional)
 * @property priority Nivel de prioridad de la tarea
 * @property completed Indica si la tarea está completada
 * @property createdAt Fecha de creación de la tarea
 * @property userId ID del usuario dueño de la tarea
 */
data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: String = "",
    val priority: Priority = Priority.MEDIUM,
    val completed: Boolean = false,
    val createdAt: String = "",
    val userId: String = ""
)

/**
 * Enum que define los niveles de prioridad para las tareas
 */
enum class Priority {
    HIGH,    // Prioridad alta - color rojo
    MEDIUM,  // Prioridad media - color amarillo
    LOW      // Prioridad baja - color verde
}