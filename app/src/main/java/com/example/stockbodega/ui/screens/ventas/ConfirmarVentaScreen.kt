package com.example.stockbodega.ui.screens.ventas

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.stockbodega.ui.components.FiltroChips
import com.example.stockbodega.ui.components.StockTopBar
import com.example.stockbodega.util.soles
import com.example.stockbodega.viewmodel.VentaViewModel

// EXPO (RF-13 / P08): se elige Boleta o Ticket y la forma de pago.
// NO hay factura, RUC ni IGV: es un comprobante INTERNO (la app no se conecta a SUNAT).
// Si paga en efectivo, la app calcula el vuelto.
@Composable
fun ConfirmarVentaScreen(
    vm: VentaViewModel,
    onConfirmada: () -> Unit,
    onVolver: () -> Unit
) {
    val tipos = listOf("BOLETA", "TICKET")
    val metodos = listOf("EFECTIVO", "YAPE", "PLIN", "TARJETA")
    fun bonito(texto: String) = texto.lowercase().replaceFirstChar { it.uppercase() }

    Scaffold(topBar = { StockTopBar("Confirmar venta", onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Total a cobrar", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        vm.total.soles(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${vm.items.size} productos · ${vm.items.sumOf { it.cantidad }} unidades",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text("Tipo de comprobante", style = MaterialTheme.typography.titleMedium)
            FiltroChips(tipos, vm.tipoComprobante, ::bonito) { vm.tipoComprobante = it }

            Text("Método de pago", style = MaterialTheme.typography.titleMedium)
            FiltroChips(metodos, vm.metodoPago, ::bonito) { vm.metodoPago = it }

            // Solo en efectivo se pide el monto recibido y se calcula el vuelto
            if (vm.metodoPago == "EFECTIVO") {
                OutlinedTextField(
                    value = vm.montoRecibido,
                    onValueChange = { vm.montoRecibido = it },
                    label = { Text("Monto recibido (S/)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                val vuelto = vm.vuelto
                if (vuelto != null && vuelto >= 0) {
                    Text(
                        "Vuelto a entregar: ${vuelto.soles()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onVolver, modifier = Modifier.weight(1f)) { Text("Atrás") }
                Button(
                    onClick = { vm.confirmar(onConfirmada) },
                    enabled = !vm.guardando,
                    modifier = Modifier.weight(2f)
                ) { Text("Registrar venta") }
            }
        }
    }
}

