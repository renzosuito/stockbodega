package com.example.stockbodega.ui.screens.reportes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.ui.components.FiltroChips
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.compartirTexto
import com.example.stockbodega.util.soles
import com.example.stockbodega.viewmodel.ReportesViewModel

// EXPO (RF-16 / P16): REPORTES. Total vendido, ventas por día (gráfico de barras hecho solo
// con Box, sin librerías), productos más vendidos y valor del inventario. Se puede compartir.
@Composable
fun ReportesScreen(onVolver: () -> Unit, vm: ReportesViewModel = viewModel()) {
    val periodo by vm.periodo.collectAsState()
    val porDia by vm.ventasPorDia.collectAsState()
    val top by vm.topProductos.collectAsState()
    val total by vm.totalPeriodo.collectAsState()
    val inventario by vm.valorInventario.collectAsState()
    val context = LocalContext.current

    Scaffold(topBar = { StockTopBar("Reportes", onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FiltroChips(
                opciones = listOf(Periodo.HOY, Periodo.SEMANA, Periodo.MES),
                seleccionada = periodo,
                etiqueta = { it.etiqueta },
                onSeleccion = { vm.periodo.value = it }
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Total vendido", style = MaterialTheme.typography.bodySmall)
                        Text(total.soles(), fontWeight = FontWeight.Bold)
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Valor del inventario", style = MaterialTheme.typography.bodySmall)
                        Text(inventario.soles(), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Ventas por día", style = MaterialTheme.typography.titleMedium)
            if (porDia.isEmpty()) {
                Text("Sin ventas en este periodo", style = MaterialTheme.typography.bodySmall)
            } else {
                // Gráfico: la barra más alta mide 100 dp; las demás, proporcional
                val maximo = porDia.maxOf { it.total }.coerceAtLeast(1.0)
                Row(
                    Modifier.fillMaxWidth().height(130.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    porDia.takeLast(10).forEach { d ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height((100 * d.total / maximo).dp.coerceAtLeast(4.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(d.dia, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Text("Productos más vendidos", style = MaterialTheme.typography.titleMedium)
            if (top.isEmpty()) {
                Text("Sin datos", style = MaterialTheme.typography.bodySmall)
            }
            top.forEachIndexed { i, p ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${i + 1}. ${p.nombre}")
                    Text("${p.unidades} unid.", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    val texto = buildString {
                        appendLine("Reporte StockBodega (${periodo.etiqueta})")
                        appendLine("Total vendido: ${total.soles()}")
                        appendLine("Valor del inventario: ${inventario.soles()}")
                        appendLine("Más vendidos:")
                        top.forEachIndexed { i, p -> appendLine("${i + 1}. ${p.nombre} - ${p.unidades} unid.") }
                    }
                    compartirTexto(context, "Reporte de ventas", texto)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Compartir reporte") }
            Spacer(Modifier.height(16.dp))
        }
    }
}