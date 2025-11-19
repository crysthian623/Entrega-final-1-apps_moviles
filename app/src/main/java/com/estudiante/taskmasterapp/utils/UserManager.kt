package com.estudiante.taskmasterapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.estudiante.taskmasterapp.data.models.User
import com.google.gson.Gson

object UserManager {
    private const val PREFS_NAME = "TaskMasterPrefs"
    private const val KEY_USER = "current_user"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"

    private var sharedPreferences: SharedPreferences? = null
    private val gson = Gson()

    fun init(context: Context) {
        if (sharedPreferences == null) {
            sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveUser(user: User) {
        sharedPreferences?.edit()?.apply {
            putString(KEY_USER, gson.toJson(user))
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun getCurrentUser(): User? {
        val userJson = sharedPreferences?.getString(KEY_USER, null)
        return if (userJson != null) {
            try {
                gson.fromJson(userJson, User::class.java)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences?.getBoolean(KEY_IS_LOGGED_IN, false) ?: false
    }

    fun logout() {
        sharedPreferences?.edit()?.apply {
            remove(KEY_USER)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }

    fun getUserId(): String {
        return getCurrentUser()?.id ?: ""
    }
}

