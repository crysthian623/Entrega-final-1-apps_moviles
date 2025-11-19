package com.estudiante.taskmasterapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.estudiante.taskmasterapp.ui.navigation.AppNavigation
import com.estudiante.taskmasterapp.ui.theme.TaskMasterAppTheme
import com.estudiante.taskmasterapp.utils.UserManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inicializar UserManager
        UserManager.init(this)
        setContent {
            TaskMasterAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()  // ← Navegación completa
                }
            }
        }
    }
}

@Preview(showBackground = true)
@androidx.compose.runtime.Composable
fun GreetingPreview() {
    TaskMasterAppTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¡TaskMaster App!",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Vista previa",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}