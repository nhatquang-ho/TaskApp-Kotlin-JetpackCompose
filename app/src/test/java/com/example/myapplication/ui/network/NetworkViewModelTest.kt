package com.example.myapplication.ui.network

import app.cash.turbine.test
import com.example.myapplication.network.CrudCrudApi
import com.example.myapplication.network.RemoteItem
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkViewModelTest {

    private val api: CrudCrudApi = mockk()
    private lateinit var viewModel: NetworkViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = NetworkViewModel(apiProvider = { api })
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchData updates items state`() = runTest {
        // Arrange
        val remoteItems = listOf(RemoteItem(id = "1", name = "Test", value = "Value"))
        coEvery { api.getAll(any()) } returns remoteItems

        // Act
        viewModel.fetchData()

        // Assert
        viewModel.items.test {
            assertEquals(remoteItems, awaitItem())
        }
    }

    @Test
    fun `createItem calls api and refreshes data`() = runTest {
        // Arrange
        viewModel.itemName.value = "New Item"
        viewModel.itemValue.value = "New Value"
        coEvery { api.create(any(), any()) } returns RemoteItem(id = "2", name = "New Item", value = "New Value")
        coEvery { api.getAll(any()) } returns emptyList()

        // Act
        viewModel.createItem()

        // Assert
        coVerify { api.create(any(), match { it.name == "New Item" && it.value == "New Value" }) }
        assertEquals("", viewModel.itemName.value)
        assertEquals("", viewModel.itemValue.value)
        coVerify { api.getAll(any()) }
    }

    @Test
    fun `deleteItem calls api and refreshes data`() = runTest {
        // Arrange
        val idToDelete = "123"
        coEvery { api.delete(any(), idToDelete) } returns Unit
        coEvery { api.getAll(any()) } returns emptyList()

        // Act
        viewModel.deleteItem(idToDelete)

        // Assert
        coVerify { api.delete(any(), idToDelete) }
        coVerify { api.getAll(any()) }
    }
}
