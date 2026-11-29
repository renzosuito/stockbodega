package com.example.stockbodega.data.repository

import androidx.room.withTransaction
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.dao.ItemGuia
import com.example.stockbodega.data.dao.ResumenGuia
import com.example.stockbodega.data.model.DetalleDocAlmacen
import com.example.stockbodega.data.model.DocumentoAlmacen
import com.example.stockbodega.data.model.MovimientoKardex
import com.example.stockbodega.data.model.Producto
import com.example.stockbodega.data.model.TipoMovimiento
import com.example.stockbodega.data.model.TipoOperacion
import kotlinx.coroutines.flow.Flow

// Un renglón de la guía mientras se arma: producto + cantidad (sin precios, sin proveedor)
data class ItemAlmacen(val producto: Producto, val cantidad: Int)

class AlmacenRepository(private val db: AppDatabase) {

    private val almacenDao = db.almacenDao()
    private val productoDao = db.productoDao()
    private val kardexDao = db.kardexDao()

    fun buscarProductos(texto: String): Flow<List<Producto>> = productoDao.buscar(texto)

    suspend fun productoPorCodigo(codigo: String): Producto? = productoDao.obtenerPorCodigo(codigo)

    fun guias(tipo: String, desde: Long, hasta: Long): Flow<List<ResumenGuia>> =
        almacenDao.resumenes(tipo, desde, hasta)

    suspend fun detalle(idDocumento: Int): List<ItemGuia> = almacenDao.detallesDe(idDocumento)

    // EXPO (RF-09 / P11-P12): GUÍA DE INTERNAMIENTO. Solo registra CANTIDADES que entran.
    // Es una transacción: guía + renglones + suma de stock + kardex, todo junto o nada.
    suspend fun registrarIngreso(items: List<ItemAlmacen>, idUsuario: Int): Result<String> =
        registrar(items, TipoOperacion.INGRESO, "GI-%04d", "", idUsuario)

    // EXPO (RF-10): MERMA = baja de mercadería (vencido, dañado, perdido). Resta stock.
    suspend fun registrarMerma(items: List<ItemAlmacen>, motivo: String, idUsuario: Int): Result<String> =
        registrar(items, TipoOperacion.MERMA, "GS-%04d", motivo, idUsuario)

    private suspend fun registrar(
        items: List<ItemAlmacen>,
        tipo: String,
        formato: String,
        motivo: String,
        idUsuario: Int
    ): Result<String> = try {
        val esMerma = tipo == TipoOperacion.MERMA
        Result.success(
            db.withTransaction {
                // Una merma no puede dejar el stock en negativo
                if (esMerma) {
                    for (item in items) {
                        val stock = productoDao.stockDe(item.producto.idProducto)
                        if (stock < item.cantidad) {
                            throw IllegalStateException(
                                "Stock insuficiente de ${item.producto.nombre} (hay $stock)"
                            )
                        }
                    }
                }
                val numero = String.format(formato, almacenDao.contar(tipo) + 1)
                val ahora = System.currentTimeMillis()

                val idDoc = almacenDao.insertarDocumento(
                    DocumentoAlmacen(
                        tipoOperacion = tipo,
                        numeroGuia = numero,
                        fecha = ahora,
                        motivo = motivo,
                        idUsuario = idUsuario
                    )
                ).toInt()

                almacenDao.insertarDetalles(
                    items.map { DetalleDocAlmacen(idDocumento = idDoc, idProducto = it.producto.idProducto, cantidad = it.cantidad) }
                )

                for (item in items) {
                    val id = item.producto.idProducto
                    productoDao.ajustarStock(id, if (esMerma) -item.cantidad else item.cantidad)
                    kardexDao.insertar(
                        MovimientoKardex(
                            idProducto = id,
                            fecha = ahora,
                            tipoMovimiento = if (esMerma) TipoMovimiento.MERMA else TipoMovimiento.ENTRADA,
                            cantidad = item.cantidad,
                            saldoResultante = productoDao.stockDe(id),
                            referenciaDocumento = numero
                        )
                    )
                }
                numero
            }
        )
    } catch (e: Exception) {
        Result.failure(e)
    }
}
