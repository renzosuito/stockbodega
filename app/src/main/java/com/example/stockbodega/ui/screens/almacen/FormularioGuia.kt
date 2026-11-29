package com.example.stockbodega.ui.screens.almacen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.stockbodega.ui.components.SelectorDesplegable
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.escanearCodigo
import com.example.stockbodega.viewmodel.AlmacenFormViewModel

// EXPO: formulario común. La Guía de internamiento (esMerma = false) y la Merma (esMerma = true)
// se dibujan con el MISMO código; la merma solo agrega el selector de motivo y valida el stock.
// La guía lleva SOLO productos y cantidades: sin proveedor, sin factura, sin precios.
@Composable
fun FormularioGuia(
    titulo: String,
    esMerma: Boolean,
    textoBoton: String,
    vm: AlmacenFormViewModel,
    onListo: () -> Unit,
    onVolver: () -> Unit
) {
    val sugerencias by vm.sugerencias.collectAsState()
    val context = LocalContext.current

    Scaffold(topBar = { StockTopBar(titulo, onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (esMerma) {
                SelectorDesplegable(
                    etiqueta = "Motivo de la merma",
                    opciones = vm.motivos,
                    seleccion = vm.motivo,
                    onSeleccion = { vm.motivo = vm.motivos[it] }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = vm.busqueda,
                    onValueChange = { vm.busqueda = it },
                    label = { Text("Buscar producto o código") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { escanearCodigo(context) { vm.seleccionarPorCodigo(it) } }) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear código")
                }
            }

            sugerencias.take(4).forEach { p ->
                Card(Modifier.fillMaxWidth().clickable { vm.seleccionar(p) }) {
                    Column(Modifier.padding(10.dp)) {
                        Text(p.nombre, fontWeight = FontWeight.Bold)
                        Text("${p.marca} · Stock: ${p.stockActual}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            vm.seleccionado?.let { p ->
                Text("Producto: ${p.nombre} (stock ${p.stockActual})", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = vm.cantidad,
                        onValueChange = { vm.cantidad = it.filter { c -> c.isDigit() } },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = { vm.agregar(esMerma) }) { Text("Agregar") }
                }
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Text("Productos de la guía (${vm.items.size})", style = MaterialTheme.typography.titleMedium)
            vm.items.forEachIndexed { posicion, item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.producto.nombre, modifier = Modifier.weight(1f))
                        Text("x ${item.cantidad}", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { vm.quitar(posicion) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Quitar")
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { vm.registrar(esMerma) { onListo() } },
                enabled = vm.items.isNotEmpty() && !vm.guardando,
                modifier = Modifier.fillMaxWidth()
            ) { Text(textoBoton) }
            Spacer(Modifier.height(16.dp))
        }
    }
}
