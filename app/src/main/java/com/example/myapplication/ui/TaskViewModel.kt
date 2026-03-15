package com.example.myapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.TaskDao
import com.example.myapplication.data.TaskEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskViewModel(private val taskDao: TaskDao) : ViewModel() {

    // 1. ÉTAT POUR L'ÉCRAN LISTE
    private val _tasksState = MutableStateFlow<List<TaskEntity>>(emptyList())
    val tasksState: StateFlow<List<TaskEntity>> = _tasksState.asStateFlow()

    init {
        viewModelScope.launch {
            taskDao.getAllTasks().collect { tasks ->
                _tasksState.value = tasks
            }
        }
    }

    fun onTaskCheckedChange(task: TaskEntity, isChecked: Boolean) {
        viewModelScope.launch {
            taskDao.updateTask(task.copy(isCompleted = isChecked))
        }
    }

    fun onDeleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    // 2. ÉTAT POUR L'ÉCRAN AJOUTER/MODIFIER
    val currentTaskTitle = MutableStateFlow("")
    val currentTaskDescription = MutableStateFlow("")

    fun saveTask() {
        if (currentTaskTitle.value.isNotBlank()) {
            viewModelScope.launch {
                val newTask = TaskEntity(
                    title = currentTaskTitle.value,
                    description = currentTaskDescription.value
                )
                taskDao.insertTask(newTask)
                currentTaskTitle.value = ""
                currentTaskDescription.value = ""
            }
        }
    }
}

class TaskViewModelFactory(private val taskDao: TaskDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(taskDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
