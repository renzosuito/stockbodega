package com.example.stockbodega.data.repository

import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.model.ProvCliente
import kotlinx.coroutines.flow.Flow

// EXPO (RF-15): directorio de clientes y proveedores (una sola tabla). No se vincula a las guías.
class ProvClienteRepository(db: AppDatabase) {
    private val dao = db.provClienteDao()

    fun buscar(texto: String): Flow<List<ProvCliente>> = dao.buscar(texto)

    suspend fun guardar(p: ProvCliente) {
        if (p.idProvCliente == 0) dao.insertar(p) else dao.actualizar(p)
    }
}
