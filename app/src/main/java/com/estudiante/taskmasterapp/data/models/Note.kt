package com.estudiante.taskmasterapp.data.models

/**
 * Modelo de datos para representar una nota en la aplicación
 * @property id Identificador único de la nota
 * @property title Título de la nota
 * @property content Contenido/texto de la nota
 * @property category Categoría para organizar las notas
 * @property createdAt Fecha de creación de la nota
 * @property userId ID del usuario dueño de la nota
 */
data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val createdAt: String = "",
    val userId: String = ""
)