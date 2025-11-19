package com.estudiante.taskmasterapp.data.models

/**
 * Modelo de datos para representar un usuario de la aplicación
 * @property id Identificador único del usuario
 * @property name Nombre completo del usuario
 * @property email Correo electrónico (usado para login)
 * @property password Contraseña (solo para registro)
 * @property createdAt Fecha de creación del usuario
 */
data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val createdAt: String = ""
)