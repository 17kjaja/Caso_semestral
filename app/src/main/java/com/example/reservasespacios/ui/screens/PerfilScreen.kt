package com.example.reservasespacios.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservasespacios.viewmodel.CuentaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onVolver: () -> Unit,
    vm: CuentaViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(Unit) {
        vm.cargarPerfilActual()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Usuario: ${state.usuario}", style = MaterialTheme.typography.titleMedium)
                    Text("Rol asignado: ${state.perfil}", color = MaterialTheme.colorScheme.primary)
                }
            }

            OutlinedTextField(
                value = state.nombre,
                onValueChange = vm::onNombreChange,
                label = { Text("Nombre completo") },
                isError = state.nombreError != null,
                trailingIcon = { if (state.nombreError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.nombreError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.clave,
                onValueChange = vm::onClaveChange,
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = state.claveError != null,
                trailingIcon = { if (state.claveError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.claveError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.confirmarClave,
                onValueChange = vm::onConfirmarClaveChange,
                label = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = state.confirmarClaveError != null,
                trailingIcon = { if (state.confirmarClaveError != null) Icon(Icons.Default.Error, null) },
                supportingText = { state.confirmarClaveError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            state.mensajeGeneral?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = vm::guardarPerfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios")
            }
        }
    }
}