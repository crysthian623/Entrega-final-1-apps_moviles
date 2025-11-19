package com.estudiante.taskmasterapp.utils

/**
 * Utilidades para validación de formularios
 * Contiene funciones para validar diferentes tipos de datos
 */
object Validators {

    /**
     * Valida si un email tiene formato correcto
     * @param email Email a validar
     * @return true si el email es válido, false en caso contrario
     */
    fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})"
        return email.matches(emailRegex.toRegex())
    }

    /**
     * Valida si una contraseña cumple con los requisitos mínimos
     * @param password Contraseña a validar
     * @return true si la contraseña es válida (mínimo 6 caracteres)
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    /**
     * Valida si un nombre no está vacío
     * @param name Nombre a validar
     * @return true si el nombre es válido
     */
    fun isValidName(name: String): Boolean {
        return name.trim().isNotEmpty()
    }

    /**
     * Valida si un título de tarea/nota es válido
     * @param title Título a validar
     * @return true si el título es válido (no vacío)
     */
    fun isValidTitle(title: String): Boolean {
        return title.trim().isNotEmpty()
    }
}