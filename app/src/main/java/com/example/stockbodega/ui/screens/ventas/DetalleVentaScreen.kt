package com.example.stockbodega.ui.screens.ventas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stockbodega.data.repository.ItemDetalle
import com.example.stockbodega.ui.components.EstadoVacio
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.escanearCodigo
import com.example.stockbodega.util.soles
import com.example.stockbodega.viewmodel.VentaViewModel

// EXPO (RF-12 / P07): DETALLE DE VENTA (antes "carrito de compras"). El vendedor busca o
// escanea productos, ajusta cantidades con − y +, y abajo ve el total en tiempo real.
// "Continuar" solo se habilita si hay al menos un producto.
@Composable
fun DetalleVentaScreen(
    vm: VentaViewModel,
    onContinuar: () -> Unit,
    onVolver: () -> Unit
) {
    val sugerencias by vm.sugerencias.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = { StockTopBar("Detalle de venta", onVolver) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", style = MaterialTheme.typography.titleMedium)
                        Text(
                            vm.total.soles(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onContinuar,
                        enabled = vm.items.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Continuar") }
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = vm.busqueda,
                    onValueChange = { vm.busqueda = it },
                    label = { Text("Buscar producto o código") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { escanearCodigo(context) { vm.agregarPorCodigo(it) } }) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear código")
                }
            }

            // Resultados del buscador: al tocar uno se agrega al detalle
            sugerencias.take(4).forEach { p ->
                Card(Modifier.fillMaxWidth().padding(top = 4.dp).clickable { vm.agregar(p) }) {
                    Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre, fontWeight = FontWeight.Bold)
                            Text("${p.marca} · Stock: ${p.stockActual}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(p.precioVenta.soles(), fontWeight = FontWeight.Bold)
                    }
                }
            }

            vm.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(Modifier.height(8.dp))
            if (vm.items.isEmpty()) {
                EstadoVacio("Busca o escanea un producto para empezar la venta")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(vm.items) { posicion, item ->
                        FilaDetalle(
                            item = item,
                            onMenos = { vm.cambiarCantidad(posicion, item.cantidad - 1) },
                            onMas = { vm.cambiarCantidad(posicion, item.cantidad + 1) },
                            onQuitar = { vm.quitar(posicion) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaDetalle(
    item: ItemDetalle,
    onMenos: () -> Unit,
    onMas: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.producto.nombre, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onQuitar) {
                    Icon(Icons.Default.Delete, contentDescription = "Quitar")
                }
            }
            Text("P. unit.: ${item.producto.precioVenta.soles()}", style = MaterialTheme.typography.bodySmall)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onMenos) { Text("−") }
                    Text("  ${item.cantidad}  ", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = onMas) { Text("+") }
                }
                Text(item.subtotal.soles(), fontWeight = FontWeight.Bold)
            }
        }
    }
}
