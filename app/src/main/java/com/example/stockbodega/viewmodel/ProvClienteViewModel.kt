package com.example.stockbodega.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockbodega.data.AppDatabase
import com.example.stockbodega.data.model.ProvCliente
import com.example.stockbodega.data.repository.ProvClienteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProvClienteViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ProvClienteRepository(AppDatabase.getDatabase(app))

    var busqueda by mutableStateOf("")
    var filtro by mutableStateOf("TODOS")   // TODOS, CLIENTES, PROVEEDORES

    val lista: StateFlow<List<ProvCliente>> = snapshotFlow { busqueda }
        .flatMapLatest { repo.buscar(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---- Formulario (se muestra en un AlertDialog) ----
    var editando by mutableStateOf<ProvCliente?>(null)
    var mostrarForm by mutableStateOf(false)
    var documento by mutableStateOf("")
    var nombre by mutableStateOf("")
    var telefono by mutableStateOf("")
    var direccion by mutableStateOf("")
    var esCliente by mutableStateOf(true)
    var esProveedor by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun nuevo() {
        editar(null)
    }

    fun editar(p: ProvCliente?) {
        editando = p
        documento = p?.numDocumento ?: ""
        nombre = p?.nombreRazonSocial ?: ""
        telefono = p?.telefono ?: ""
        direccion = p?.direccion ?: ""
        esCliente = p?.esCliente ?: true
        esProveedor = p?.esProveedor ?: false
        error = null
        mostrarForm = true
    }

    fun cerrarForm() {
        mostrarForm = false
    }

    fun guardar() {
        // Validaciones: DNI = 8 dígitos (persona), RUC = 11 dígitos (empresa)
        val soloDigitos = documento.all { it.isDigit() }
        when {
            !soloDigitos || (documento.length != 8 && documento.length != 11) ->
                error = "Documento inválido: DNI de 8 dígitos o RUC de 11"
            nombre.isBlank() -> error = "Escribe el nombre o razón social"
            !esCliente && !esProveedor -> error = "Marca cliente, proveedor o ambos"
            else -> viewModelScope.launch {
                repo.guardar(
                    ProvCliente(
                        idProvCliente = editando?.idProvCliente ?: 0,
                        numDocumento = documento,
                        nombreRazonSocial = nombre.trim(),
                        telefono = telefono.trim(),
                        direccion = direccion.trim(),
                        esCliente = esCliente,
                        esProveedor = esProveedor,
                        esEmpresa = documento.length == 11
                    )
                )
                mostrarForm = false
            }
        }
    }
}
