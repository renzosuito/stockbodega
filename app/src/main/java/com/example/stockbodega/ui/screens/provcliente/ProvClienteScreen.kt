package com.example.stockbodega.ui.screens.provcliente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.ui.components.EstadoVacio
import com.example.stockbodega.ui.components.FiltroChips
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.viewmodel.ProvClienteViewModel

// EXPO (RF-15 / P15): directorio de clientes y proveedores en UNA sola tabla (idea del profesor).
// Solo es una agenda: NO se vincula a las guías ni a las ventas.
@Composable
fun ProvClienteScreen(onVolver: () -> Unit, vm: ProvClienteViewModel = viewModel()) {
    val lista by vm.lista.collectAsState()
    val visibles = when (vm.filtro) {
        "CLIENTES" -> lista.filter { it.esCliente }
        "PROVEEDORES" -> lista.filter { it.esProveedor }
        else -> lista
    }

    Scaffold(
        topBar = { StockTopBar("Clientes y proveedores", onVolver) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { vm.nuevo() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = vm.busqueda,
                onValueChange = { vm.busqueda = it },
                label = { Text("Buscar por nombre o documento") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            FiltroChips(
                opciones = listOf("TODOS", "CLIENTES", "PROVEEDORES"),
                seleccionada = vm.filtro,
                etiqueta = { it.lowercase().replaceFirstChar { c -> c.uppercase() } },
                onSeleccion = { vm.filtro = it }
            )
            Spacer(Modifier.height(8.dp))

            if (visibles.isEmpty()) {
                EstadoVacio("No hay registros")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibles, key = { it.idProvCliente }) { p ->
                        Card(onClick = { vm.editar(p) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(p.nombreRazonSocial, fontWeight = FontWeight.Bold)
                                Text(
                                    (if (p.esEmpresa) "RUC " else "DNI ") + p.numDocumento,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                val roles = listOfNotNull(
                                    if (p.esCliente) "Cliente" else null,
                                    if (p.esProveedor) "Proveedor" else null
                                ).joinToString(" y ")
                                Text(roles, style = MaterialTheme.typography.bodySmall)
                                if (p.telefono.isNotBlank()) {
                                    Text("Tel. ${p.telefono}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (vm.mostrarForm) {
        AlertDialog(
            onDismissRequest = { vm.cerrarForm() },
            title = { Text(if (vm.editando == null) "Nuevo registro" else "Editar registro") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = vm.documento,
                        onValueChange = { vm.documento = it.filter { c -> c.isDigit() }.take(11) },
                        label = { Text("DNI (8) o RUC (11)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = vm.nombre,
                        onValueChange = { vm.nombre = it },
                        label = { Text("Nombre o razón social") }
                    )
                    OutlinedTextField(
                        value = vm.telefono,
                        onValueChange = { vm.telefono = it },
                        label = { Text("Teléfono") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    OutlinedTextField(
                        value = vm.direccion,
                        onValueChange = { vm.direccion = it },
                        label = { Text("Dirección") }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = vm.esCliente, onCheckedChange = { vm.esCliente = it })
                        Text("Cliente")
                        Checkbox(checked = vm.esProveedor, onCheckedChange = { vm.esProveedor = it })
                        Text("Proveedor")
                    }
                    vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = { TextButton(onClick = { vm.guardar() }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { vm.cerrarForm() }) { Text("Cancelar") } }
        )
    }
}
