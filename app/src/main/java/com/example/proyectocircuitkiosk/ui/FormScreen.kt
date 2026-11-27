package com.example.proyectocircuitkiosk.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyectocircuitkiosk.ui.theme.PcbDarkSlate
import com.example.proyectocircuitkiosk.ui.theme.PcbEmerald
import com.example.proyectocircuitkiosk.viewmodel.KioskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    viewModel: KioskViewModel,
    componenteId: Long?,
    onVolver: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val form = uiState.formulario
    val esEdicion = componenteId != null && componenteId > 0L

    LaunchedEffect(componenteId) {
        if (esEdicion) {
            viewModel.cargarComponenteParaEditar(componenteId!!)
        }
    }

    val categoriasDisponibles = listOf("Placas", "Sensores", "Herramientas", "Semiconductores", "Actuadores")
    var menuExpandido by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (esEdicion) "Editar Componente" else "Registrar Componente",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (esEdicion) {
                        IconButton(onClick = { viewModel.eliminarComponenteActual(onVolver) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFFCA5A5))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PcbDarkSlate)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = form.nombre,
                onValueChange = { viewModel.actualizarCampoFormulario(nombre = it) },
                label = { Text("Nombre del componente *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Selector desplegable de categorías
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = form.categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { menuExpandido = true }
                )
                DropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    categoriasDisponibles.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                viewModel.actualizarCampoFormulario(categoria = opcion)
                                menuExpandido = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = form.especificaciones,
                onValueChange = { viewModel.actualizarCampoFormulario(especificaciones = it) },
                label = { Text("Especificaciones técnicas (Voltaje, Protocolo, Pines)") },
                placeholder = { Text("Ej. 3.3V | Protocolo I2C | 4 Pines") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.precioUnitario,
                    onValueChange = { viewModel.actualizarCampoFormulario(precioUnitario = it) },
                    label = { Text("Precio Unitario ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = form.precioPaquete,
                    onValueChange = { viewModel.actualizarCampoFormulario(precioPaquete = it) },
                    label = { Text("Precio Paquete ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

            }

            OutlinedTextField(
                value = form.stock,
                onValueChange = { viewModel.actualizarCampoFormulario(stock = it) },
                label = { Text("Piezas disponibles en inventario (Stock)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = form.imageUrl,
                onValueChange = { viewModel.actualizarCampoFormulario(imageUrl = it) },
                label = { Text("URL de imagen (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.guardarComponente(onVolver) },
                enabled = form.nombre.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PcbEmerald)
            ) {
                Text(
                    text = if (esEdicion) "Guardar Cambios" else "Registrar en Inventario",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}