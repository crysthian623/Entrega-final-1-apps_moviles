package com.estudiante.taskmasterapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.estudiante.taskmasterapp.ui.auth.LoginScreen
import com.estudiante.taskmasterapp.ui.auth.RegisterScreen
import com.estudiante.taskmasterapp.ui.tasks.TasksScreen
import com.estudiante.taskmasterapp.ui.tasks.CreateTaskScreen
import com.estudiante.taskmasterapp.ui.tasks.EditTaskScreen
import com.estudiante.taskmasterapp.ui.notes.NotesScreen
import com.estudiante.taskmasterapp.ui.notes.CreateNoteScreen
import com.estudiante.taskmasterapp.ui.notes.EditNoteScreen
import com.estudiante.taskmasterapp.ui.dashboard.DashboardScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val TASKS = "tasks"
    const val CREATE_TASK = "create_task"
    private const val EDIT_TASK_BASE = "edit_task"
    const val EDIT_TASK_WITH_ARG = "$EDIT_TASK_BASE/{taskId}"
    const val NOTES = "notes"
    const val CREATE_NOTE = "create_note"
    private const val EDIT_NOTE_BASE = "edit_note"
    const val EDIT_NOTE_WITH_ARG = "$EDIT_NOTE_BASE/{noteId}"
    const val DASHBOARD = "dashboard"

    fun editTaskRoute(taskId: String) = "$EDIT_TASK_BASE/$taskId"
    fun editNoteRoute(noteId: String) = "$EDIT_NOTE_BASE/$noteId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                navController = navController,
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                navController = navController,
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.TASKS) {
            TasksScreen(navController = navController)
        }

        // ✅ PANTALLA PARA CREAR TAREAS
        composable(Routes.CREATE_TASK) {
            CreateTaskScreen(navController = navController)
        }

        // ✅ PANTALLA PARA EDITAR TAREAS
        composable(
            route = Routes.EDIT_TASK_WITH_ARG,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            EditTaskScreen(
                navController = navController,
                taskId = taskId
            )
        }

        composable(Routes.NOTES) {
            NotesScreen(navController = navController)
        }

        composable(Routes.CREATE_NOTE) {
            CreateNoteScreen(navController = navController)
        }

        composable(
            route = Routes.EDIT_NOTE_WITH_ARG,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            EditNoteScreen(
                navController = navController,
                noteId = noteId
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(navController = navController)
        }
    }
}