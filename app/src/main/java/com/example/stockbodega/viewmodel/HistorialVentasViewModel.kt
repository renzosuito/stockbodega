package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.Sesion
import com.example.stockbodega.data.dao.ItemVentaVista
import com.example.stockbodega.data.model.Venta
import com.example.stockbodega.data.repository.VentaRepository
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.rangoDe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

// EXPO (RF-14 / P10): historial de ventas por periodo.
// CONTROL DE ROLES: el Administrador ve todas las ventas; el Vendedor solo las suyas.
@OptIn(ExperimentalCoroutinesApi::class)
class HistorialVentasViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = VentaRepository(AppDatabase.getDatabase(app))

    val periodo = MutableStateFlow(Periodo.HOY)

    val ventas: StateFlow<List<Venta>> = periodo
        .flatMapLatest { p ->
            val (desde, hasta) = rangoDe(p)
            val idUsuario = if (Sesion.esAdmin) 0 else (Sesion.usuario?.idUsuario ?: -1)
            repo.ventas(desde, hasta, idUsuario)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cambiarPeriodo(nuevo: Periodo) {
        periodo.value = nuevo
    }

    suspend fun detalle(idVenta: Int): List<ItemVentaVista> = repo.detalleDe(idVenta)
}
