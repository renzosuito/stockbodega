package com.example.stockbodega

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.model.Categoria
import com.example.stockbodega.data.model.Producto
import com.example.stockbodega.data.model.Rol
import com.example.stockbodega.data.model.Usuario
import com.example.stockbodega.data.repository.ItemDetalle
import com.example.stockbodega.data.repository.VentaRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Prueba instrumentada: corre en el emulador con una BD en memoria (se borra al terminar).
@RunWith(AndroidJUnit4::class)
class VentaRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: VentaRepository
    private lateinit var producto: Producto

    @Before
    fun preparar() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repo = VentaRepository(db)

        // Por las claves foráneas hay que crear primero usuario y categoría
        db.usuarioDao().insertar(
            Usuario(nombreCompleto = "Test", username = "test", claveHash = "x", rol = Rol.ADMINISTRADOR)
        )
        db.categoriaDao().insertar(Categoria(nombre = "Abarrotes"))
        val id = db.productoDao().insertar(
            Producto(
                codigoBarras = "111", nombre = "Arroz", marca = "Costeño", idCategoria = 1,
                precioCompra = 3.0, precioVenta = 4.5, stockActual = 10, stockMinimo = 2
            )
        ).toInt()
        producto = db.productoDao().obtenerPorId(id)!!
    }

    @After
    fun cerrar() {
        db.close()
    }

    @Test
    fun vender_descuenta_stock_y_escribe_kardex() = runBlocking {
        val r = repo.registrarVenta(listOf(ItemDetalle(producto, 3)), "BOLETA", "EFECTIVO", 1)
        assertTrue(r.isSuccess)
        assertEquals("B001-00000001", r.getOrNull())
        assertEquals(7, db.productoDao().stockDe(producto.idProducto))
    }

    @Test
    fun no_se_puede_vender_mas_que_el_stock() = runBlocking {
        val r = repo.registrarVenta(listOf(ItemDetalle(producto, 50)), "TICKET", "YAPE", 1)
        assertTrue(r.isFailure)
        assertEquals(10, db.productoDao().stockDe(producto.idProducto))
    }
}