package com.example.myapplication.ui.network

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.network.RemoteItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkScreen(viewModel: NetworkViewModel, onBack: () -> Unit) {
    val items by viewModel.items.collectAsState()
    val apiId by viewModel.apiId.collectAsState()
    val resourceName by viewModel.resourceName.collectAsState()
    val itemName by viewModel.itemName.collectAsState()
    val itemValue by viewModel.itemValue.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CrudCrud API") },
                actions = {
                    IconButton(onClick = { viewModel.fetchData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Configuration", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = apiId,
                onValueChange = { viewModel.apiId.value = it },
                label = { Text("API ID (partie variable)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = resourceName,
                onValueChange = { viewModel.resourceName.value = it },
                label = { Text("Resource Name") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Nouvel Item / Update", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = itemName,
                onValueChange = { viewModel.itemName.value = it },
                label = { Text("Nom") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = itemValue,
                onValueChange = { viewModel.itemValue.value = it },
                label = { Text("Valeur") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.createItem() },
                modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
            ) {
                Text("Créer (POST)")
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.color
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items) { item ->
                    Card(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.bodyLarge)
                                Text(item.value, style = MaterialTheme.typography.bodySmall)
                                Text("ID: ${item.id}", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { viewModel.updateItem(item.id ?: "") }) {
                                Icon(Icons.Default.Edit, contentDescription = "Update")
                            }
                            IconButton(onClick = { viewModel.deleteItem(item.id ?: "") }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
            
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Retour aux tâches locales")
            }
        }
    }
}
