package com.example.myapplication.ui

import app.cash.turbine.test
import com.example.myapplication.data.TaskDao
import com.example.myapplication.data.TaskEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModelTest {

    private val taskDao: TaskDao = mockk(relaxed = true)
    private lateinit var viewModel: TaskViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        // Mock par défaut pour getAllTasks
        every { taskDao.getAllTasks() } returns flowOf(emptyList())
        viewModel = TaskViewModel(taskDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `tasksState initialement vide`() = runTest {
        viewModel.tasksState.test {
            assertEquals(emptyList<TaskEntity>(), awaitItem())
        }
    }

    @Test
    fun `saveTask insère une tâche si le titre n'est pas vide`() = runTest {
        // Arrange
        val title = "Acheter du pain"
        val description = "Au blé complet"
        viewModel.currentTaskTitle.value = title
        viewModel.currentTaskDescription.value = description

        // Act
        viewModel.saveTask()

        // Assert
        coVerify { 
            taskDao.insertTask(match { it.title == title && it.description == description }) 
        }
        assertEquals("", viewModel.currentTaskTitle.value)
        assertEquals("", viewModel.currentTaskDescription.value)
    }

    @Test
    fun `saveTask n'insère rien si le titre est vide`() = runTest {
        // Arrange
        viewModel.currentTaskTitle.value = "  "

        // Act
        viewModel.saveTask()

        // Assert
        coVerify(exactly = 0) { taskDao.insertTask(any()) }
    }

    @Test
    fun `onTaskCheckedChange met à jour la tâche avec le nouvel état`() = runTest {
        // Arrange
        val task = TaskEntity(id = 1, title = "Test", isCompleted = false)

        // Act
        viewModel.onTaskCheckedChange(task, true)

        // Assert
        coVerify { taskDao.updateTask(match { it.id == 1 && it.isCompleted }) }
    }

    @Test
    fun `onDeleteTask supprime la tâche via le DAO`() = runTest {
        // Arrange
        val task = TaskEntity(id = 1, title = "Test")

        // Act
        viewModel.onDeleteTask(task)

        // Assert
        coVerify { taskDao.deleteTask(task) }
    }
}
