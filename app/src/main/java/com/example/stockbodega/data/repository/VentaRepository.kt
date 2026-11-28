package com.example.stockbodega.data.repository

import androidx.room.withTransaction
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.dao.ItemVentaVista
import com.example.stockbodega.data.model.DetalleVenta
import com.example.stockbodega.data.model.EstadoVenta
import com.example.stockbodega.data.model.MovimientoKardex
import com.example.stockbodega.data.model.Producto
import com.example.stockbodega.data.model.TipoMovimiento
import com.example.stockbodega.data.model.Venta
import kotlinx.coroutines.flow.Flow

// Un renglón del "Detalle de venta" mientras se arma (todavía no está guardado en la BD)
data class ItemDetalle(val producto: Producto, val cantidad: Int) {
    val subtotal: Double get() = producto.precioVenta * cantidad
}

class VentaRepository(private val db: AppDatabase) {

    private val ventaDao = db.ventaDao()
    private val productoDao = db.productoDao()
    private val kardexDao = db.kardexDao()

    fun buscarProductos(texto: String): Flow<List<Producto>> = productoDao.buscar(texto)

    suspend fun productoPorCodigo(codigo: String): Producto? = productoDao.obtenerPorCodigo(codigo)

    fun ventas(desde: Long, hasta: Long, idUsuario: Int): Flow<List<Venta>> =
        ventaDao.listar(desde, hasta, idUsuario)

    suspend fun detalleDe(idVenta: Int): List<ItemVentaVista> = ventaDao.detalleDe(idVenta)

    // EXPO (RF-12 / RF-13): REGISTRAR UNA VENTA es una TRANSACCIÓN. Dentro de withTransaction
    // todo se guarda junto o no se guarda nada. Si falla el paso 4, se deshacen los pasos 1 a 3.
    // Pasos: 1) verificar stock  2) guardar la venta con su número de comprobante
    //        3) guardar el detalle  4) descontar stock y anotar cada salida en el kardex
    suspend fun registrarVenta(
        items: List<ItemDetalle>,
        tipoComprobante: String,   // "BOLETA" o "TICKET"
        metodoPago: String,        // "EFECTIVO", "YAPE", "PLIN" o "TARJETA"
        idUsuario: Int
    ): Result<String> = try {
        Result.success(
            db.withTransaction {
                // 1) Nadie puede vender más de lo que hay (se vuelve a leer el stock real)
                for (item in items) {
                    val stock = productoDao.stockDe(item.producto.idProducto)
                    if (stock < item.cantidad) {
                        throw IllegalStateException(
                            "Stock insuficiente de ${item.producto.nombre} (quedan $stock)"
                        )
                    }
                }

                // 2) Número correlativo: B001-00000001, B001-00000002, ...
                val prefijo = if (tipoComprobante == "BOLETA") "B001" else "T001"
                val numero = ventaDao.contar(tipoComprobante) + 1
                val serieNumero = prefijo + "-" + numero.toString().padStart(8, '0')
                val ahora = System.currentTimeMillis()
                val total = items.sumOf { it.subtotal }

                val idVenta = ventaDao.insertarVenta(
                    Venta(
                        tipoComprobante = tipoComprobante,
                        serieNumero = serieNumero,
                        fecha = ahora,
                        metodoPago = metodoPago,
                        total = total,
                        estado = EstadoVenta.EMITIDA,   // pasó de EnCurso (en memoria) a Emitida
                        idUsuario = idUsuario
                    )
                ).toInt()

                // 3) Detalle de venta: el precio queda CONGELADO en este momento
                ventaDao.insertarDetalles(
                    items.map {
                        DetalleVenta(
                            idVenta = idVenta,
                            idProducto = it.producto.idProducto,
                            cantidad = it.cantidad,
                            precioUnitario = it.producto.precioVenta,
                            subtotal = it.subtotal
                        )
                    }
                )

                // 4) Descontar stock y registrar la SALIDA en el kardex con el saldo resultante
                for (item in items) {
                    val id = item.producto.idProducto
                    productoDao.ajustarStock(id, -item.cantidad)
                    kardexDao.insertar(
                        MovimientoKardex(
                            idProducto = id,
                            fecha = ahora,
                            tipoMovimiento = TipoMovimiento.SALIDA,
                            cantidad = item.cantidad,
                            saldoResultante = productoDao.stockDe(id),
                            referenciaDocumento = serieNumero
                        )
                    )
                }
                serieNumero
            }
        )
    } catch (e: Exception) {
        Result.failure(e)
    }
}


