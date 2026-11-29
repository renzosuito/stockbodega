package com.example.stockbodega.data.repository

import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.model.MovimientoKardex
import com.example.stockbodega.data.model.Producto
import kotlinx.coroutines.flow.Flow

// EXPO (RF-11): el kardex solo se CONSULTA; los movimientos los escriben las ventas y las guías.
class KardexRepository(db: AppDatabase) {
    private val kardexDao = db.kardexDao()
    private val productoDao = db.productoDao()

    fun buscarProductos(texto: String): Flow<List<Producto>> = productoDao.buscar(texto)

    fun movimientos(idProducto: Int, desde: Long, hasta: Long): Flow<List<MovimientoKardex>> =
        kardexDao.movimientos(idProducto, desde, hasta)
}
