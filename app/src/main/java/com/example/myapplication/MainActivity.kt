package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.ui.AddTaskScreen
import com.example.myapplication.ui.TaskListScreen
import com.example.myapplication.ui.TaskViewModel
import com.example.myapplication.ui.TaskViewModelFactory
import com.example.myapplication.ui.network.NetworkScreen
import com.example.myapplication.ui.network.NetworkViewModel
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val taskDao = database.taskDao()
        val viewModelFactory = TaskViewModelFactory(taskDao)

        setContent {
            MyApplicationTheme {
                val viewModel: TaskViewModel = viewModel(factory = viewModelFactory)
                val networkViewModel: NetworkViewModel = viewModel()
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        TaskListScreen(
                            viewModel = viewModel,
                            onNavigateToAddTask = { navController.navigate("add") },
                            onNavigateToNetwork = { navController.navigate("network") }
                        )
                    }
                    composable("add") {
                        AddTaskScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("network") {
                        NetworkScreen(
                            viewModel = networkViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
