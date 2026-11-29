package com.example.stockbodega.ui.screens.almacen

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.viewmodel.AlmacenFormViewModel

// EXPO (RF-09 / P12): GUÍA DE INTERNAMIENTO. Registra qué productos y CUÁNTAS unidades
// ingresan al almacén. Al guardar, el stock sube y el kardex anota una ENTRADA.
@Composable
fun GuiaInternamientoScreen(
    onListo: () -> Unit,
    onVolver: () -> Unit,
    vm: AlmacenFormViewModel = viewModel()
) {
    FormularioGuia(
        titulo = "Guía de internamiento",
        esMerma = false,
        textoBoton = "Registrar guía",
        vm = vm,
        onListo = onListo,
        onVolver = onVolver
    )
}
