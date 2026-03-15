package com.example.myapplication.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(viewModel: TaskViewModel, onBack: () -> Unit) {
    // On observe les états des champs de texte.
    val title by viewModel.currentTaskTitle.collectAsState()
    val description by viewModel.currentTaskDescription.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter une tâche") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.currentTaskTitle.value = it },
                label = { Text("Titre") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.currentTaskDescription.value = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 5
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.saveTask()
                    // Après sauvegarde, on retourne en arrière.
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                // Le bouton est désactivé si le titre est vide.
                enabled = title.isNotBlank()
            ) {
                Text("Sauvegarder")
            }
        }
    }
}