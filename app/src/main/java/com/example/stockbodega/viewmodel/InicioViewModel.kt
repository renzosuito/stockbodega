package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.model.Producto
import com.example.stockbodega.util.DIA_MS
import com.example.stockbodega.util.finDelDia
import com.example.stockbodega.util.inicioDelDia
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// EXPO (P05 Inicio): resumen del día. Cada dato es un Flow de Room: si se registra una venta,
// la pantalla de inicio se actualiza SOLA, sin tener que recargar.
class InicioViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getDatabase(app)

    private val desde = inicioDelDia()
    private val hasta = finDelDia()

    val totalHoy: StateFlow<Double> = db.ventaDao().totalPeriodo(desde, hasta)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val ventasHoy: StateFlow<Int> = db.ventaDao().cantidadPeriodo(desde, hasta)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Alertas (RF-11): stock menor o igual al mínimo
    val stockBajo: StateFlow<List<Producto>> = db.productoDao().stockBajo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Alertas: productos que vencen en los próximos 7 días (o que ya vencieron)
    val porVencer: StateFlow<List<Producto>> =
        db.productoDao().porVencer(System.currentTimeMillis() + 7 * DIA_MS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}