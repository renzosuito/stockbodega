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
import com.example.stockbodega.data.repository.AlmacenRepository
import com.example.stockbodega.data.repository.ItemAlmacen
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// EXPO: un solo ViewModel sirve para la Guía de internamiento y para la Merma,
// porque ambas son "lista de productos con cantidades". Cambia solo el parámetro esMerma.
@OptIn(ExperimentalCoroutinesApi::class)
class AlmacenFormViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AlmacenRepository(AppDatabase.getDatabase(app))

    val motivos = listOf("Vencido", "Dañado", "Perdido o robado", "Otro")

    val items = mutableStateListOf<ItemAlmacen>()
    var busqueda by mutableStateOf("")
    var seleccionado by mutableStateOf<Producto?>(null)
    var cantidad by mutableStateOf("")
    var motivo by mutableStateOf("Vencido")
    var error by mutableStateOf<String?>(null)
    var guardando by mutableStateOf(false)

    val sugerencias: StateFlow<List<Producto>> = snapshotFlow { busqueda }
        .flatMapLatest { if (it.isBlank()) flowOf(emptyList()) else repo.buscarProductos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun seleccionar(p: Producto) {
        seleccionado = p
        busqueda = ""
        error = null
    }

    fun seleccionarPorCodigo(codigo: String) {
        viewModelScope.launch {
            val p = repo.productoPorCodigo(codigo)
            if (p == null) error = "Código no registrado: $codigo" else seleccionar(p)
        }
    }

    /** Agrega el producto seleccionado con la cantidad escrita a la lista de la guía. */
    fun agregar(esMerma: Boolean) {
        val p = seleccionado
        val cant = cantidad.toIntOrNull()
        when {
            p == null -> error = "Busca o escanea un producto"
            cant == null || cant <= 0 -> error = "La cantidad debe ser mayor a 0"
            else -> {
                val existente = items.indexOfFirst { it.producto.idProducto == p.idProducto }
                val total = cant + (if (existente >= 0) items[existente].cantidad else 0)
                if (esMerma && total > p.stockActual) {
                    error = "Stock disponible de ${p.nombre}: ${p.stockActual}"
                    return
                }
                if (existente >= 0) items[existente] = ItemAlmacen(p, total) else items.add(ItemAlmacen(p, cant))
                seleccionado = null
                cantidad = ""
                error = null
            }
        }
    }

    fun quitar(posicion: Int) {
        items.removeAt(posicion)
    }

    fun registrar(esMerma: Boolean, onListo: (String) -> Unit) {
        val idUsuario = Sesion.usuario?.idUsuario ?: return
        if (items.isEmpty()) {
            error = "Agrega al menos un producto"
            return
        }
        guardando = true
        val copia = items.toList()
        viewModelScope.launch {
            val resultado = if (esMerma) repo.registrarMerma(copia, motivo, idUsuario)
            else repo.registrarIngreso(copia, idUsuario)
            resultado
                .onSuccess { numero ->
                    items.clear()
                    cantidad = ""
                    seleccionado = null
                    error = null
                    onListo(numero)
                }
                .onFailure { error = it.message }
            guardando = false
        }
    }
}
