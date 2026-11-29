package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.dao.ProductoTop
import com.example.stockbodega.data.dao.VentaDia
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.rangoDe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

// EXPO (RF-16 / P16): reportes. Todo sale de consultas SQL agrupadas (GROUP BY, SUM) de Room.
@OptIn(ExperimentalCoroutinesApi::class)
class ReportesViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getDatabase(app)

    val periodo = MutableStateFlow(Periodo.SEMANA)

    val ventasPorDia: StateFlow<List<VentaDia>> = periodo
        .flatMapLatest { val (d, h) = rangoDe(it); db.reportesDao().ventasPorDia(d, h) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topProductos: StateFlow<List<ProductoTop>> = periodo
        .flatMapLatest { val (d, h) = rangoDe(it); db.reportesDao().topProductos(d, h) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPeriodo: StateFlow<Double> = periodo
        .flatMapLatest { val (d, h) = rangoDe(it); db.ventaDao().totalPeriodo(d, h) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val valorInventario: StateFlow<Double> = db.reportesDao().valorInventario()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
}