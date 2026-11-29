package com.example.stockbodega.ui.screens.kardex

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.data.model.TipoMovimiento
import com.example.stockbodega.ui.components.EstadoVacio
import com.example.stockbodega.ui.components.FiltroChips
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.fechaHora
import com.example.stockbodega.viewmodel.KardexViewModel

// EXPO (RF-11 / P14): KARDEX = historial de un producto. Cada fila dice cuánto entró (+),
// cuánto salió (−) y cuánto quedó (saldo). No se edita: lo escriben solas las ventas y guías.
@Composable
fun KardexScreen(onVolver: () -> Unit, vm: KardexViewModel = viewModel()) {
    val sugerencias by vm.sugerencias.collectAsState()
    val producto by vm.producto.collectAsState()
    val movimientos by vm.movimientos.collectAsState()
    val periodo by vm.periodo.collectAsState()

    Scaffold(topBar = { StockTopBar("Kardex", onVolver) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = vm.busqueda,
                onValueChange = { vm.busqueda = it },
                label = { Text("Buscar producto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            sugerencias.take(4).forEach { p ->
                Card(Modifier.fillMaxWidth().padding(top = 4.dp).clickable { vm.elegir(p) }) {
                    Text(
                        "${p.nombre} · ${p.marca}",
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            producto?.let { p ->
                Text(p.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Stock actual: ${p.stockActual}", style = MaterialTheme.typography.bodySmall)
                FiltroChips(
                    opciones = listOf(Periodo.HOY, Periodo.SEMANA, Periodo.MES, Periodo.TODO),
                    seleccionada = periodo,
                    etiqueta = { it.etiqueta },
                    onSeleccion = { vm.periodo.value = it }
                )
                Spacer(Modifier.height(8.dp))
                if (movimientos.isEmpty()) {
                    EstadoVacio("Sin movimientos en este periodo")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(movimientos, key = { it.idKardex }) { m ->
                            val signo = if (m.tipoMovimiento == TipoMovimiento.ENTRADA) "+" else "−"
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(10.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            m.tipoMovimiento.lowercase().replaceFirstChar { it.uppercase() },
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("$signo${m.cantidad}", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        "${m.fecha.fechaHora()} · ${m.referenciaDocumento}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text("Saldo: ${m.saldoResultante}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            } ?: EstadoVacio("Elige un producto para ver su historial")
        }
    }
}
