package com.example.stockbodega.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.stockbodega.data.Sesion
import com.example.stockbodega.ui.screens.almacen.GuiaInternamientoScreen
import com.example.stockbodega.ui.screens.almacen.HistorialAlmacenScreen
import com.example.stockbodega.ui.screens.almacen.MermaScreen
import com.example.stockbodega.ui.screens.configuracion.ConfiguracionScreen
import com.example.stockbodega.ui.screens.inicio.InicioScreen
import com.example.stockbodega.ui.screens.kardex.KardexScreen
import com.example.stockbodega.ui.screens.login.LoginScreen
import com.example.stockbodega.ui.screens.mas.MasScreen
import com.example.stockbodega.ui.screens.productos.ProductoFormScreen
import com.example.stockbodega.ui.screens.productos.ProductosScreen
import com.example.stockbodega.ui.screens.provcliente.ProvClienteScreen
import com.example.stockbodega.ui.screens.reportes.ReportesScreen
import com.example.stockbodega.ui.screens.usuarios.UsuariosScreen
import com.example.stockbodega.ui.screens.ventas.ConfirmarVentaScreen
import com.example.stockbodega.ui.screens.ventas.DetalleVentaScreen
import com.example.stockbodega.ui.screens.ventas.HistorialVentasScreen
import com.example.stockbodega.ui.screens.ventas.VentaRegistradaScreen
import com.example.stockbodega.viewmodel.VentaViewModel

// IMPORTANTE: este archivo referencia las pantallas de TODOS. Se agrega AL FINAL,
// cuando ya estén subidas las pantallas de los 5 integrantes (si no, no compila).
// EXPO: Esta es la "central" de la app: define qué pantalla se muestra en cada ruta y
// dibuja la barra de navegación inferior (Inicio, Productos, Ventas, Almacén, Más).
@Composable
fun StockBodegaApp() {
    val nav = rememberNavController()
    // El detalle de venta se comparte entre 3 pantallas (detalle -> confirmar -> registrada),
    // por eso el ViewModel se crea aquí, una sola vez, y se le pasa a cada una.
    val ventaVm: VentaViewModel = viewModel()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val principales = listOf(Rutas.INICIO, Rutas.PRODUCTOS, Rutas.VENTAS, Rutas.ALMACEN, Rutas.MAS)

    Scaffold(
        bottomBar = {
            // La barra inferior solo aparece en las 5 pantallas principales
            if (rutaActual in principales) {
                BarraInferior(rutaActual) { ruta -> irATab(nav, ruta) }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Rutas.LOGIN,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rutas.LOGIN) {
                LoginScreen(onLoginExitoso = {
                    nav.navigate(Rutas.INICIO) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                })
            }

            composable(Rutas.INICIO) {
                InicioScreen(
                    onNuevaVenta = { nav.navigate(Rutas.DETALLE_VENTA) },
                    onNuevoIngreso = { nav.navigate(Rutas.GUIA_NUEVA) },
                    onNuevaMerma = { nav.navigate(Rutas.MERMA) },
                    onEditarProducto = { nav.navigate(Rutas.productoForm(it)) }
                )
            }

            // ---- Catálogo ----
            composable(Rutas.PRODUCTOS) {
                ProductosScreen(
                    onNuevo = { nav.navigate(Rutas.productoForm(0)) },
                    onEditar = { nav.navigate(Rutas.productoForm(it)) }
                )
            }
            composable(
                route = Rutas.PRODUCTO_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                ProductoFormScreen(
                    idProducto = entry.arguments?.getInt("id") ?: 0,
                    onVolver = { nav.popBackStack() }
                )
            }

            // ---- Ventas ----
            composable(Rutas.VENTAS) {
                HistorialVentasScreen(onNuevaVenta = { nav.navigate(Rutas.DETALLE_VENTA) })
            }
            composable(Rutas.DETALLE_VENTA) {
                DetalleVentaScreen(
                    vm = ventaVm,
                    onContinuar = { nav.navigate(Rutas.CONFIRMAR_VENTA) },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.CONFIRMAR_VENTA) {
                ConfirmarVentaScreen(
                    vm = ventaVm,
                    onConfirmada = {
                        nav.navigate(Rutas.VENTA_REGISTRADA) {
                            popUpTo(Rutas.DETALLE_VENTA) { inclusive = true }
                        }
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.VENTA_REGISTRADA) {
                VentaRegistradaScreen(
                    vm = ventaVm,
                    onNuevaVenta = {
                        nav.navigate(Rutas.DETALLE_VENTA) {
                            popUpTo(Rutas.VENTA_REGISTRADA) { inclusive = true }
                        }
                    },
                    onInicio = {
                        nav.navigate(Rutas.INICIO) { popUpTo(Rutas.INICIO) { inclusive = true } }
                    }
                )
            }

            // ---- Almacén ----
            composable(Rutas.ALMACEN) {
                HistorialAlmacenScreen(
                    onNuevoIngreso = { nav.navigate(Rutas.GUIA_NUEVA) },
                    onNuevaMerma = { nav.navigate(Rutas.MERMA) }
                )
            }
            composable(Rutas.GUIA_NUEVA) {
                GuiaInternamientoScreen(onListo = { nav.popBackStack() }, onVolver = { nav.popBackStack() })
            }
            composable(Rutas.MERMA) {
                MermaScreen(onListo = { nav.popBackStack() }, onVolver = { nav.popBackStack() })
            }
            composable(Rutas.KARDEX) { KardexScreen(onVolver = { nav.popBackStack() }) }
            composable(Rutas.PROVCLIENTE) { ProvClienteScreen(onVolver = { nav.popBackStack() }) }

            // ---- Reportes, usuarios, configuración y menú "Más" ----
            composable(Rutas.REPORTES) { ReportesScreen(onVolver = { nav.popBackStack() }) }
            composable(Rutas.USUARIOS) { UsuariosScreen(onVolver = { nav.popBackStack() }) }
            composable(Rutas.CONFIG) { ConfiguracionScreen(onVolver = { nav.popBackStack() }) }
            composable(Rutas.MAS) {
                MasScreen(
                    onIr = { nav.navigate(it) },
                    onCerrarSesion = {
                        Sesion.cerrar()
                        ventaVm.nuevaVenta()
                        nav.navigate(Rutas.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
                    }
                )
            }
        }
    }
}

private data class Tab(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector,
    val soloAdmin: Boolean = false
)

@Composable
private fun BarraInferior(rutaActual: String?, onSeleccion: (String) -> Unit) {
    val tabs = listOf(
        Tab(Rutas.INICIO, "Inicio", Icons.Default.Home),
        Tab(Rutas.PRODUCTOS, "Productos", Icons.Default.Inventory2),
        Tab(Rutas.VENTAS, "Ventas", Icons.Default.ShoppingCart),
        Tab(Rutas.ALMACEN, "Almacén", Icons.Default.Store, soloAdmin = true),
        Tab(Rutas.MAS, "Más", Icons.Default.MoreHoriz)
    )
    NavigationBar {
        // CONTROL DE ROLES: el Vendedor no ve la pestaña Almacén
        tabs.filter { !it.soloAdmin || Sesion.esAdmin }.forEach { tab ->
            NavigationBarItem(
                selected = rutaActual == tab.ruta,
                onClick = { onSeleccion(tab.ruta) },
                icon = { Icon(tab.icono, contentDescription = tab.etiqueta) },
                label = { Text(tab.etiqueta) }
            )
        }
    }
}

private fun irATab(nav: NavHostController, ruta: String) {
    nav.navigate(ruta) {
        popUpTo(Rutas.INICIO) { saveState = true }   // no apilar pantallas al cambiar de pestaña
        launchSingleTop = true
        restoreState = true
    }
}