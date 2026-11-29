package com.example.stockbodega.ui.screens.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.data.Sesion
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.fechaCorta
import com.example.stockbodega.util.soles
import com.example.stockbodega.viewmodel.InicioViewModel

// EXPO (P05): pantalla de INICIO. Saluda al usuario, muestra lo vendido hoy, los accesos
// rápidos y las alertas (stock bajo y por vencer). Tocar una alerta abre el producto.
@Composable
fun InicioScreen(
    onNuevaVenta: () -> Unit,
    onNuevoIngreso: () -> Unit,
    onNuevaMerma: () -> Unit,
    onEditarProducto: (Int) -> Unit,
    vm: InicioViewModel = viewModel()
) {
    val totalHoy by vm.totalHoy.collectAsState()
    val ventasHoy by vm.ventasHoy.collectAsState()
    val stockBajo by vm.stockBajo.collectAsState()
    val porVencer by vm.porVencer.collectAsState()
    val usuario = Sesion.usuario

    Scaffold(topBar = { StockTopBar("Inicio") }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Hola, ${usuario?.nombreCompleto ?: ""}",
                style = MaterialTheme.typography.titleLarge
            )

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Ventas de hoy", style = MaterialTheme.typography.bodyMedium)
                    Text(totalHoy.soles(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("$ventasHoy ventas", style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(onClick = onNuevaVenta, modifier = Modifier.fillMaxWidth()) { Text("Nueva venta") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onNuevoIngreso, modifier = Modifier.weight(1f)) { Text("Nuevo ingreso") }
                OutlinedButton(onClick = onNuevaMerma, modifier = Modifier.weight(1f)) { Text("Nueva merma") }
            }

            Text("Alertas", style = MaterialTheme.typography.titleMedium)
            if (stockBajo.isEmpty() && porVencer.isEmpty()) {
                Text("Todo en orden. No hay alertas.", style = MaterialTheme.typography.bodyMedium)
            }
            stockBajo.forEach { p ->
                Card(onClick = { onEditarProducto(p.idProducto) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Stock bajo: ${p.nombre}", fontWeight = FontWeight.Bold)
                        Text("Quedan ${p.stockActual} (mínimo ${p.stockMinimo})", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            porVencer.forEach { p ->
                Card(onClick = { onEditarProducto(p.idProducto) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Por vencer: ${p.nombre}", fontWeight = FontWeight.Bold)
                        Text(
                            "Vence el ${p.fechaVencimiento?.fechaCorta() ?: "-"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}