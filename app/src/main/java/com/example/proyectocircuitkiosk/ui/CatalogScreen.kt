package com.example.proyectocircuitkiosk.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.proyectocircuitkiosk.model.BomItem
import com.example.proyectocircuitkiosk.model.Componente
import com.example.proyectocircuitkiosk.model.Pedido
import com.example.proyectocircuitkiosk.ui.theme.*
import com.example.proyectocircuitkiosk.viewmodel.EstadoPago
import com.example.proyectocircuitkiosk.viewmodel.KioskUiState
import com.example.proyectocircuitkiosk.viewmodel.KioskViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: KioskViewModel,
    onNavegarAgregar: () -> Unit,
    onNavegarEditar: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val componentes by viewModel.componentesFiltrados.collectAsState()
    val context = LocalContext.current

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val categorias = listOf("Todos", "Placas", "Sensores", "Herramientas", "Semiconductores", "Actuadores")

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = PcbDarkSlate,
                drawerContentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = PcbEmerald, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Voltix", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Panel de usuario", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                        }
                    }

                    // Selector de Rol: Cliente vs Admin/Proveedor
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.esModoAdmin) "Modo Admin / Caja" else "Modo Cliente",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.esModoAdmin) PcbGoldPad else PcbEmerald
                                )
                                Text(
                                    text = if (uiState.esModoAdmin) "Stock y cobro en terminal" else "Armar lista y ver pedidos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                            Switch(
                                checked = uiState.esModoAdmin,
                                onCheckedChange = { viewModel.alternarModoAdmin(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PcbGoldPad)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFF334155), modifier = Modifier.padding(vertical = 8.dp))
                    Text("ACCIONES", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), modifier = Modifier.padding(vertical = 6.dp))

                    if (uiState.esModoAdmin) {
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null) },
                            label = { Text("Registrar Componente") },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.prepararNuevoComponente()
                                onNavegarAgregar()
                            },
                            colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = Color.White, unselectedIconColor = PcbGoldPad)
                        )
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.PointOfSale, contentDescription = null) },
                            label = { Text("Cobrar Pendientes (${uiState.pedidosPendientes.size})") },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.abrirCerrarModalPedidos(true)
                            },
                            colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = Color.White, unselectedIconColor = PcbEmerald)
                        )
                    } else {
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                            label = { Text("Mi Lista (${uiState.totalPiezasBom} pzas)") },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.abrirCerrarModalBom(true)
                            },
                            colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = Color.White, unselectedIconColor = PcbGoldPad)
                        )
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.History, contentDescription = null) },
                            label = { Text("Mis Pedidos (${uiState.pedidos.size})") },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.abrirCerrarModalPedidos(true)
                            },
                            colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = Color.White, unselectedIconColor = PcbEmerald)
                        )
                    }

                    HorizontalDivider(color = Color(0xFF334155), modifier = Modifier.padding(vertical = 8.dp))
                    Text("CATEGORÍAS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), modifier = Modifier.padding(vertical = 6.dp))

                    categorias.forEach { cat ->
                        val seleccionada = uiState.categoriaSeleccionada == cat
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.DeveloperBoard, contentDescription = null) },
                            label = { Text(cat) },
                            selected = seleccionada,
                            onClick = {
                                viewModel.seleccionarCategoria(cat)
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = PcbEmerald.copy(alpha = 0.25f),
                                selectedTextColor = PcbEmerald,
                                selectedIconColor = PcbEmerald,
                                unselectedTextColor = Color(0xFFCBD5E1),
                                unselectedIconColor = Color(0xFF94A3B8)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(color = Color(0xFF334155), modifier = Modifier.padding(vertical = 8.dp))

                    Surface(color = Color(0xFF1E293B), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Sensors, contentDescription = null, tint = PcbGoldPad, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("ESP32 Activa", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                Text("NFC + Sensor Puerta", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PcbDarkSlate)
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.White)
                            }
                            Icon(Icons.Default.Memory, contentDescription = null, tint = PcbEmerald, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Voltix", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (uiState.esModoAdmin) "Admin • Inventario y Caja" else "Cliente • Catálogo Lista",
                                    color = if (uiState.esModoAdmin) PcbGoldPad else Color(0xFF94A3B8),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.esModoAdmin) {
                                // Admin: Botón de Pedidos Pendientes por cobrar + Alta
                                IconButton(onClick = { viewModel.abrirCerrarModalPedidos(true) }) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.pedidosPendientes.isNotEmpty()) {
                                                Badge(containerColor = Color.Red, contentColor = Color.White) {
                                                    Text(uiState.pedidosPendientes.size.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.PointOfSale, contentDescription = "Cobrar Pendientes", tint = Color.White)
                                    }
                                }
                                IconButton(onClick = {
                                    viewModel.prepararNuevoComponente()
                                    onNavegarAgregar()
                                }) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Nuevo", tint = Color.White)
                                }
                            } else {
                                // Cliente: Botón de Lista BOM + Historial de Pedidos
                                IconButton(onClick = { viewModel.abrirCerrarModalBom(true) }) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.totalPiezasBom > 0) {
                                                Badge(containerColor = PcbGoldPad, contentColor = Color.White) {
                                                    Text(uiState.totalPiezasBom.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = "Lista", tint = Color.White)
                                    }
                                }
                                IconButton(onClick = { viewModel.abrirCerrarModalPedidos(true) }) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.pedidosPendientes.isNotEmpty()) {
                                                Badge(containerColor = PcbEmerald, contentColor = Color.White) {
                                                    Text(uiState.pedidosPendientes.size.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = "Mis Pedidos", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.textoBusqueda,
                        onValueChange = { viewModel.actualizarBusqueda(it) },
                        placeholder = { Text("Buscar") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PcbDarkSlate) },
                        trailingIcon = {
                            if (uiState.textoBusqueda.isNotEmpty()) {
                                IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = PcbEmerald,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .background(PcbBackground)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categorias) { categoria ->
                        val seleccionado = uiState.categoriaSeleccionada == categoria
                        FilterChip(
                            selected = seleccionado,
                            onClick = { viewModel.seleccionarCategoria(categoria) },
                            label = { Text(categoria, fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PcbDarkSlate, selectedLabelColor = Color.White)
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(168.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(componentes, key = { it.id }) { componente ->
                        ComponenteTecnicoCard(
                            componente = componente,
                            esModoAdmin = uiState.esModoAdmin,
                            onEditar = {
                                if (uiState.esModoAdmin) onNavegarEditar(componente.id)
                                else Toast.makeText(context, "Activa Modo Admin para editar inventario", Toast.LENGTH_SHORT).show()
                            },
                            onAgregarBom = { cantidad ->
                                viewModel.agregarAlBom(componente, cantidad)
                                Toast.makeText(context, "Añadido: $cantidad x ${componente.nombre}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // 1. Modal BOM (Solo Clientes)
            if (uiState.mostrarModalBom && !uiState.esModoAdmin) {
                ModalBomCliente(
                    uiState = uiState,
                    onCambiarCantidad = { item, delta -> viewModel.cambiarCantidadBom(item, delta) },
                    onQuitarItem = { bomId -> viewModel.quitarDelBom(bomId) },
                    onConfirmarPedido = { viewModel.confirmarPedidoCliente() },
                    onCerrar = { viewModel.abrirCerrarModalBom(false) }
                )
            }

            // 2. Modal Pedidos (Cliente ve Pendientes+Pagados; Admin solo ve Pendientes y cobra)
            if (uiState.mostrarModalPedidos) {
                ModalPedidos(
                    uiState = uiState,
                    onSeleccionarCobro = { pedido -> viewModel.seleccionarPedidoParaCobrar(pedido) },
                    onIniciarHardware = { viewModel.iniciarEsperaHardware() },
                    onResultadoPago = { res -> viewModel.procesarResultadoPago(res) },
                    onCerrar = { viewModel.abrirCerrarModalPedidos(false) }
                )
            }

            // 3. Alerta Antirrobo Sensor Ultrasónico en Puerta
            if (uiState.alarmaPuertaActiva) {
                AlertDialog(
                    onDismissRequest = {},
                    containerColor = Color(0xFFFEF2F2),
                    icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(42.dp)) },
                    title = { Text("¡ALERTA DE SEGURIDAD!", color = Color.Red, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        Text(
                            text = "Se detectó movimiento en la puerta con pedidos sin pagar.\n\n\"Se han ido sin pagar, llamando al 911...\"",
                            color = Color(0xFF7F1D1D),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.silenciarAlarmaPuerta() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Detener Alarma")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ComponenteTecnicoCard(
    componente: Componente,
    esModoAdmin: Boolean,
    onEditar: () -> Unit,
    onAgregarBom: (Int) -> Unit
) {
    var cantidadSeleccionada by remember { mutableIntStateOf(1) }

    ElevatedCard(
        onClick = onEditar,
        colors = CardDefaults.elevatedCardColors(containerColor = PcbCardSurface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC)),
                contentAlignment = Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    model = componente.imageUrl,
                    contentDescription = componente.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = { Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(44.dp)) }
                )

                Surface(
                    color = PcbDarkSlate.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(componente.categoria, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(componente.nombre, color = Color(0xFF0F172A), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))

            Surface(color = PcbSpecBadge, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                Text(componente.especificaciones, color = PcbSpecText, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("$${String.format("%.2f", componente.precioUnitario)}", color = Color(0xFF0F172A), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text("Paquete (10+): $${String.format("%.2f", componente.precioPaquete)}", color = PcbEmerald, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)

            Spacer(modifier = Modifier.height(8.dp))

            if (esModoAdmin) {
                // Admin: Visualiza el inventario disponible en tiempo real
                Surface(
                    color = if (componente.stock > 5) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("En inventario:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF334155))
                        Text(
                            text = "${componente.stock} pzas",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (componente.stock > 5) PcbEmerald else Color.Red
                        )
                    }
                }
            } else {
                // Cliente: Selector de cantidad y botón Añadir a BOM
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(34.dp).border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                    ) {
                        IconButton(onClick = { if (cantidadSeleccionada > 1) cantidadSeleccionada-- }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                        Text(cantidadSeleccionada.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 2.dp))
                        IconButton(onClick = { cantidadSeleccionada++ }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }

                    Button(
                        onClick = {
                            onAgregarBom(cantidadSeleccionada)
                            cantidadSeleccionada = 1
                        },
                        modifier = Modifier.weight(1f).height(34.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PcbGoldPad, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("Añadir", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalBomCliente(
    uiState: KioskUiState,
    onCambiarCantidad: (BomItem, Int) -> Unit,
    onQuitarItem: (Long) -> Unit,
    onConfirmarPedido: () -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Mi Lista de Materiales", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (uiState.listaBom.isEmpty()) {
                    Text("Tu lista está vacía. Añade componentes del catálogo para generar un pedido.")
                } else {
                    uiState.listaBom.forEach { item ->
                        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp)).padding(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(item.nombre, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                IconButton(onClick = { onQuitarItem(item.bomId) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color.Red)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onCambiarCantidad(item, -1) }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    Text("${item.cantidad} pzas", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onCambiarCantidad(item, 1) }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text("$${String.format("%.2f", item.subtotal)}", fontWeight = FontWeight.ExtraBold, color = PcbDarkSlate)
                            }
                        }
                    }
                    HorizontalDivider()
                    Text("Total a pagar en caja: $${String.format("%.2f", uiState.totalBom)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        confirmButton = {
            if (uiState.listaBom.isNotEmpty()) {
                Button(onClick = onConfirmarPedido, colors = ButtonDefaults.buttonColors(containerColor = PcbEmerald)) {
                    Text("Confirmar Pedido")
                }
            }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}

@Composable
private fun ModalPedidos(
    uiState: KioskUiState,
    onSeleccionarCobro: (Pedido) -> Unit,
    onIniciarHardware: () -> Unit,
    onResultadoPago: (EstadoPago) -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                text = if (uiState.esModoAdmin) "Caja: Pedidos Pendientes" else "Historial de Mis Pedidos",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Sección 1: Pedidos Pendientes (Visible para ambos roles)
                Text("PENDIENTES DE PAGO (${uiState.pedidosPendientes.size})", style = MaterialTheme.typography.labelMedium, color = PcbGoldPad, fontWeight = FontWeight.Bold)

                if (uiState.pedidosPendientes.isEmpty()) {
                    Text("No hay pedidos pendientes.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    uiState.pedidosPendientes.forEach { pedido ->
                        val seleccionado = uiState.pedidoEnCobro?.pedidoId == pedido.pedidoId
                        Surface(
                            color = if (seleccionado) Color(0xFFE0F2FE) else Color(0xFFFFFBEB),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Pedido #${pedido.pedidoId}", fontWeight = FontWeight.Bold)
                                    Text("$${String.format("%.2f", pedido.total)}", fontWeight = FontWeight.ExtraBold, color = PcbDarkSlate)
                                }
                                Text(pedido.resumenItems, style = MaterialTheme.typography.bodySmall)
                                Text(pedido.fecha, style = MaterialTheme.typography.labelSmall, color = Color.Gray)

                                // Botón de cobrar EXCLUSIVO para el Admin
                                if (uiState.esModoAdmin) {
                                    Button(
                                        onClick = { onSeleccionarCobro(pedido) },
                                        modifier = Modifier.fillMaxWidth().height(34.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PcbDarkSlate),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Cobrar este pedido", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                // Panel de Cobro activo en Caja (Solo Admin)
                if (uiState.esModoAdmin && uiState.pedidoEnCobro != null) {
                    HorizontalDivider()
                    Text("Cobrando Pedido #${uiState.pedidoEnCobro.pedidoId} ($${String.format("%.2f", uiState.pedidoEnCobro.total)})", fontWeight = FontWeight.Bold, color = PcbDarkSlate)

                    if (uiState.estadoPago == EstadoPago.ESPERANDO_HARDWARE) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Acerca tarjeta NFC...", style = MaterialTheme.typography.labelMedium)
                        }
                    } else if (uiState.estadoPago == EstadoPago.RECHAZADO) {
                        Text("Tarjeta rechazada. Pedido pendiente.", color = Color.Red, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onIniciarHardware, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = PcbDarkSlate)) {
                            Text("NFC", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(onClick = { onResultadoPago(EstadoPago.PAGADO_EFECTIVO) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = PcbEmerald)) {
                            Text("Efectivo", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (uiState.estadoPago == EstadoPago.ACEPTADO || uiState.estadoPago == EstadoPago.PAGADO_EFECTIVO) {
                    Text("¡Pedido cobrado y stock descontado del inventario!", color = PcbEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }

                // Sección 2: Pedidos Pagados (Visible ÚNICAMENTE para el Cliente)
                if (!uiState.esModoAdmin) {
                    HorizontalDivider()
                    Text("PEDIDOS PAGADOS (${uiState.pedidosPagados.size})", style = MaterialTheme.typography.labelMedium, color = PcbEmerald, fontWeight = FontWeight.Bold)
                    if (uiState.pedidosPagados.isEmpty()) {
                        Text("Aún no tienes pedidos pagados.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    } else {
                        uiState.pedidosPagados.forEach { pedido ->
                            Surface(color = Color(0xFFECFDF5), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Pedido #${pedido.pedidoId} • PAGADO", fontWeight = FontWeight.Bold, color = PcbEmerald)
                                        Text("$${String.format("%.2f", pedido.total)}", fontWeight = FontWeight.Bold)
                                    }
                                    Text(pedido.resumenItems, style = MaterialTheme.typography.bodySmall)
                                    Text(pedido.fecha, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}