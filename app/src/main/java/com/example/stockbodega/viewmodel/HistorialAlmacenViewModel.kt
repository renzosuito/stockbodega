package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.dao.ItemGuia
import com.example.stockbodega.data.dao.ResumenGuia
import com.example.stockbodega.data.model.TipoOperacion
import com.example.stockbodega.data.repository.AlmacenRepository
import com.example.stockbodega.util.Periodo
import com.example.stockbodega.util.rangoDe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

// Historial de guías: se filtra por tipo (Ingresos / Mermas) y por periodo.
@OptIn(ExperimentalCoroutinesApi::class)
class HistorialAlmacenViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AlmacenRepository(AppDatabase.getDatabase(app))

    val tipo = MutableStateFlow(TipoOperacion.INGRESO)
    val periodo = MutableStateFlow(Periodo.MES)

    val guias: StateFlow<List<ResumenGuia>> = combine(tipo, periodo) { t, p -> t to p }
        .flatMapLatest { (t, p) ->
            val (desde, hasta) = rangoDe(p)
            repo.guias(t, desde, hasta)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun detalle(idDocumento: Int): List<ItemGuia> = repo.detalle(idDocumento)
}
