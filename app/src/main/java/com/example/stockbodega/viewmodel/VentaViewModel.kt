package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.Sesion
import com.example.stockbodega.data.model.Producto
import com.example.stockbodega.data.repository.ItemDetalle
import com.example.stockbodega.data.repository.VentaRepository
import com.example.stockbodega.util.aDoubleONull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Datos que muestra la pantalla "Venta registrada"
data class ComprobanteVista(
    val serieNumero: String,
    val tipo: String,
    val fecha: Long,
    val total: Double,
    val metodoPago: String,
    val recibido: Double?,
    val vuelto: Double?,
    val productos: Int,
    val unidades: Int
)

// EXPO (P07, P08, P09): este ViewModel representa la venta EN CURSO (diagrama de estados:
// EnCurso -> Emitida). Se comparte entre las 3 pantallas del flujo de venta. Mientras
// la venta está "en curso" vive solo en memoria; recién al confirmar se guarda en SQLite.
@OptIn(ExperimentalCoroutinesApi::class)
class VentaViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = VentaRepository(AppDatabase.getDatabase(app))

    // ---- Detalle de venta (antes "carrito") ----
    val items = mutableStateListOf<ItemDetalle>()
    var busqueda by mutableStateOf("")
    var error by mutableStateOf<String?>(null)

    val total: Double get() = items.sumOf { it.subtotal }

    // Sugerencias del buscador: se actualizan solas mientras el vendedor escribe
    val sugerencias: StateFlow<List<Producto>> = snapshotFlow { busqueda }
        .flatMapLatest { if (it.isBlank()) flowOf(emptyList()) else repo.buscarProductos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregar(p: Producto) {
        error = null
        val posicion = items.indexOfFirst { it.producto.idProducto == p.idProducto }
        if (posicion >= 0) {
            cambiarCantidad(posicion, items[posicion].cantidad + 1)
        } else if (p.stockActual <= 0) {
            error = "${p.nombre}: sin stock"
        } else {
            items.add(ItemDetalle(p, 1))
        }
        busqueda = ""
    }

    fun agregarPorCodigo(codigo: String) {
        viewModelScope.launch {
            val p = repo.productoPorCodigo(codigo)
            if (p == null) error = "Código no registrado: $codigo" else agregar(p)
        }
    }

    fun cambiarCantidad(posicion: Int, nueva: Int) {
        error = null
        val item = items[posicion]
        when {
            nueva <= 0 -> items.removeAt(posicion)
            // Regla: no se puede vender más de lo que hay en stock
            nueva > item.producto.stockActual ->
                error = "Stock disponible de ${item.producto.nombre}: ${item.producto.stockActual}"
            else -> items[posicion] = item.copy(cantidad = nueva)
        }
    }

    fun quitar(posicion: Int) {
        items.removeAt(posicion)
    }

    // ---- Confirmación de la venta ----
    var tipoComprobante by mutableStateOf("BOLETA")    // BOLETA o TICKET
    var metodoPago by mutableStateOf("EFECTIVO")       // EFECTIVO, YAPE, PLIN, TARJETA
    var montoRecibido by mutableStateOf("")
    var ultimoComprobante by mutableStateOf<ComprobanteVista?>(null)
    var guardando by mutableStateOf(false)

    /** Vuelto = lo que pagó el cliente menos el total (solo cuando paga en efectivo). */
    val vuelto: Double?
        get() = montoRecibido.aDoubleONull()?.let { it - total }

    fun confirmar(onListo: () -> Unit) {
        val idUsuario = Sesion.usuario?.idUsuario ?: return
        val recibido = if (metodoPago == "EFECTIVO") montoRecibido.aDoubleONull() else null
        if (metodoPago == "EFECTIVO" && (recibido == null || recibido < total)) {
            error = "El monto recibido debe cubrir el total"
            return
        }
        error = null
        guardando = true
        val copia = items.toList()
        val totalVenta = total
        viewModelScope.launch {
            repo.registrarVenta(copia, tipoComprobante, metodoPago, idUsuario)
                .onSuccess { serie ->
                    ultimoComprobante = ComprobanteVista(
                        serieNumero = serie,
                        tipo = tipoComprobante,
                        fecha = System.currentTimeMillis(),
                        total = totalVenta,
                        metodoPago = metodoPago,
                        recibido = recibido,
                        vuelto = recibido?.let { it - totalVenta },
                        productos = copia.size,
                        unidades = copia.sumOf { it.cantidad }
                    )
                    items.clear()
                    onListo()
                }
                .onFailure { error = it.message }
            guardando = false
        }
    }

    /** Deja todo listo para empezar otra venta. */
    fun nuevaVenta() {
        items.clear()
        busqueda = ""
        error = null
        tipoComprobante = "BOLETA"
        metodoPago = "EFECTIVO"
        montoRecibido = ""
        ultimoComprobante = null
    }
}

