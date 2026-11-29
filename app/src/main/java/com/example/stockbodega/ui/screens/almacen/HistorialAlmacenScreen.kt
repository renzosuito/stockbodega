package com.example.stockbodega.ui.screens.almacen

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.stockbodega.data.dao.ItemGuia
import com.example.stockbodega.data.dao.ResumenGuia
import com.example.stockbodega.data.model.TipoOperacion
import com.example.stockbodega.ui.components.EstadoVacio
import com.example.stockbodega.ui.components.FiltroChips
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.fechaHora
import com.example.stockbodega.viewmodel.HistorialAlmacenViewModel

// EXPO (P11): pantalla "Almacén". Lista las guías de internamiento (ingresos) y las de salida
// por merma. Dos botones arriba permiten crear una nueva.
@Composable
fun HistorialAlmacenScreen(
    onNuevoIngreso: () -> Unit,
    onNuevaMerma: () -> Unit,
    vm: HistorialAlmacenViewModel = viewModel()
) {
    val guias by vm.guias.collectAsState()
    val tipo by vm.tipo.collectAsState()
    val periodo by vm.periodo.collectAsState()

    Scaffold(topBar = { StockTopBar("Almacén") }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onNuevoIngreso, modifier = Modifier.weight(1f)) { Text("Nuevo ingreso") }
                OutlinedButton(onClick = onNuevaMerma, modifier = Modifier.weight(1f)) { Text("Nueva merma") }
            }
            Spacer(Modifier.height(8.dp))
            FiltroChips(
                opciones = listOf(TipoOperacion.INGRESO, TipoOperacion.MERMA),
                seleccionada = tipo,
                etiqueta = { if (it == TipoOperacion.INGRESO) "Ingresos" else "Mermas" },
                onSeleccion = { vm.tipo.value = it }
            )
            FiltroChips(
                opciones = listOf(Periodo.HOY, Periodo.SEMANA, Periodo.MES, Periodo.TODO),
                seleccionada = periodo,
                etiqueta = { it.etiqueta },
                onSeleccion = { vm.periodo.value = it }
            )
            Spacer(Modifier.height(8.dp))

            if (guias.isEmpty()) {
                EstadoVacio("No hay guías en este periodo")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(guias, key = { it.idDocumento }) { g ->
                        TarjetaGuia(g) { vm.detalle(g.idDocumento) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaGuia(guia: ResumenGuia, cargarDetalle: suspend () -> List<ItemGuia>) {
    var expandida by remember { mutableStateOf(false) }
    val detalle by produceState(initialValue = emptyList<ItemGuia>(), key1 = expandida) {
        value = if (expandida) cargarDetalle() else emptyList()
    }

    Card(onClick = { expandida = !expandida }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(guia.numeroGuia, fontWeight = FontWeight.Bold)
                Text("${guia.unidades} unid.", fontWeight = FontWeight.Bold)
            }
            Text(
                "${guia.fecha.fechaHora()} · ${guia.productos} productos",
                style = MaterialTheme.typography.bodySmall
            )
            if (guia.motivo.isNotBlank()) {
                Text("Motivo: ${guia.motivo}", style = MaterialTheme.typography.bodySmall)
            }
            if (expandida) {
                Spacer(Modifier.height(6.dp))
                detalle.forEach {
                    Text("${it.cantidad} x ${it.nombre}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
