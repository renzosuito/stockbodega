package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.model.MovimientoKardex
import com.example.stockbodega.data.model.Producto
import com.example.stockbodega.data.repository.KardexRepository
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.rangoDe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class KardexViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = KardexRepository(AppDatabase.getDatabase(app))

    var busqueda by mutableStateOf("")
    val producto = MutableStateFlow<Producto?>(null)
    val periodo = MutableStateFlow(Periodo.TODO)

    val sugerencias: StateFlow<List<Producto>> = snapshotFlow { busqueda }
        .flatMapLatest { if (it.isBlank()) flowOf(emptyList()) else repo.buscarProductos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cuando cambia el producto o el periodo, se vuelve a consultar el kardex
    val movimientos: StateFlow<List<MovimientoKardex>> = combine(producto, periodo) { p, per -> p to per }
        .flatMapLatest { (p, per) ->
            if (p == null) flowOf(emptyList())
            else {
                val (desde, hasta) = rangoDe(per)
                repo.movimientos(p.idProducto, desde, hasta)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun elegir(p: Producto) {
        producto.value = p
        busqueda = ""
    }
}
