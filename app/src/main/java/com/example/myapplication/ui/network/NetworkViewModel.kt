package com.example.myapplication.ui.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.network.CrudCrudApi
import com.example.myapplication.network.RemoteItem
import com.example.myapplication.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NetworkViewModel(private val apiProvider: (String) -> CrudCrudApi = { RetrofitClient.getApi(it) }) : ViewModel() {
    val apiId = MutableStateFlow("a3953d7c303d4db39a3ad98e13950115")
    val resourceName = MutableStateFlow("items")
    
    private val _items = MutableStateFlow<List<RemoteItem>>(emptyList())
    val items: StateFlow<List<RemoteItem>> = _items.asStateFlow()

    val itemName = MutableStateFlow("")
    val itemValue = MutableStateFlow("")

    private fun getApi() = apiProvider(apiId.value)

    fun fetchData() {
        viewModelScope.launch {
            try {
                _items.value = getApi().getAll(resourceName.value)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun createItem() {
        if (itemName.value.isBlank()) return
        viewModelScope.launch {
            try {
                getApi().create(resourceName.value, RemoteItem(name = itemName.value, value = itemValue.value))
                itemName.value = ""
                itemValue.value = ""
                fetchData()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            try {
                getApi().delete(resourceName.value, id)
                fetchData()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun updateItem(id: String) {
        viewModelScope.launch {
            try {
                getApi().update(resourceName.value, id, RemoteItem(name = itemName.value, value = itemValue.value))
                fetchData()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
