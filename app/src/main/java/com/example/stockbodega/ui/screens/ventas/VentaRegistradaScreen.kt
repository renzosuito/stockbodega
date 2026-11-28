package com.example.stockbodega.ui.screens.ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.compartirTexto
import com.example.stockbodega.util.fechaHora
import com.example.stockbodega.util.soles
import com.example.stockbodega.viewmodel.VentaViewModel

// EXPO (P09): confirmación de que la venta quedó guardada. En este punto el stock ya se
// descontó y el kardex ya tiene la salida. Se puede compartir el comprobante por WhatsApp.
@Composable
fun VentaRegistradaScreen(
    vm: VentaViewModel,
    onNuevaVenta: () -> Unit,
    onInicio: () -> Unit
) {
    val context = LocalContext.current
    val c = vm.ultimoComprobante

    Scaffold(topBar = { StockTopBar("Venta registrada") }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text("Venta registrada correctamente", style = MaterialTheme.typography.headlineSmall)

            if (c != null) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Monto total cobrado", style = MaterialTheme.typography.bodySmall)
                        Text(
                            c.total.soles(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("${c.tipo.lowercase().replaceFirstChar { it.uppercase() }} ${c.serieNumero}")
                        Text("Fecha: ${c.fecha.fechaHora()}")
                        Text("Ítems: ${c.productos} productos (${c.unidades} unidades)")
                        Text("Método de pago: ${c.metodoPago.lowercase().replaceFirstChar { it.uppercase() }}")
                        c.recibido?.let { Text("Recibido: ${it.soles()}") }
                        c.vuelto?.let { Text("Vuelto entregado: ${it.soles()}") }
                    }
                }

                OutlinedButton(
                    onClick = {
                        compartirTexto(
                            context,
                            "Comprobante ${c.serieNumero}",
                            "StockBodega\n" +
                                    "${c.tipo} ${c.serieNumero}\n" +
                                    "Fecha: ${c.fecha.fechaHora()}\n" +
                                    "Total: ${c.total.soles()}\n" +
                                    "Pago: ${c.metodoPago}"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Compartir comprobante") }
            }

            Button(
                onClick = {
                    vm.nuevaVenta()
                    onNuevaVenta()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Nueva venta") }

            Spacer(Modifier.height(4.dp))
            TextButton(onClick = {
                vm.nuevaVenta()
                onInicio()
            }) { Text("Volver al inicio") }
        }
    }
}

