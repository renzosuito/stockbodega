package com.example.stockbodega.ui.screens.ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.data.dao.ItemVentaVista
import com.example.stockbodega.data.model.Venta
import com.example.stockbodega.ui.components.EstadoVacio
import com.example.stockbodega.ui.components.FiltroChips
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.fechaHora
import com.example.stockbodega.util.soles
import com.example.stockbodega.viewmodel.HistorialVentasViewModel

// EXPO (RF-14 / P10): historial de ventas. Se toca una venta para ver sus productos.
@Composable
fun HistorialVentasScreen(
    onNuevaVenta: () -> Unit,
    vm: HistorialVentasViewModel = viewModel()
) {
    val ventas by vm.ventas.collectAsState()
    val periodo by vm.periodo.collectAsState()

    Scaffold(
        topBar = { StockTopBar("Ventas") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevaVenta,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva venta") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            FiltroChips(
                opciones = listOf(Periodo.HOY, Periodo.SEMANA, Periodo.MES),
                seleccionada = periodo,
                etiqueta = { it.etiqueta },
                onSeleccion = vm::cambiarPeriodo
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Total vendido", style = MaterialTheme.typography.bodySmall)
                        Text(ventas.sumOf { it.total }.soles(), fontWeight = FontWeight.Bold)
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("N.° de ventas", style = MaterialTheme.typography.bodySmall)
                        Text("${ventas.size}", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            if (ventas.isEmpty()) {
                EstadoVacio("No hay ventas en este periodo")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(ventas, key = { it.idVenta }) { v ->
                        TarjetaVenta(v) { vm.detalle(v.idVenta) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaVenta(venta: Venta, cargarDetalle: suspend () -> List<ItemVentaVista>) {
    var expandida by remember { mutableStateOf(false) }
    // produceState: carga el detalle solo cuando la tarjeta se expande
    val detalle by produceState(initialValue = emptyList<ItemVentaVista>(), key1 = expandida) {
        value = if (expandida) cargarDetalle() else emptyList()
    }

    Card(onClick = { expandida = !expandida }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${venta.tipoComprobante.lowercase().replaceFirstChar { it.uppercase() }} ${venta.serieNumero}",
                    fontWeight = FontWeight.Bold
                )
                Text(venta.total.soles(), fontWeight = FontWeight.Bold)
            }
            Text(
                "${venta.fecha.fechaHora()} · ${venta.metodoPago.lowercase().replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.bodySmall
            )
            if (expandida) {
                Spacer(Modifier.height(6.dp))
                detalle.forEach {
                    Text(
                        "${it.cantidad} x ${it.nombre} — ${it.subtotal.soles()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

