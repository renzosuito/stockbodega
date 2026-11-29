package com.example.stockbodega.ui.screens.almacen

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockbodega.viewmodel.AlmacenFormViewModel

// EXPO (RF-10 / P13): MERMA. Baja de productos vencidos, dañados o perdidos.
// Al guardar, el stock baja y el kardex anota una MERMA.
@Composable
fun MermaScreen(
    onListo: () -> Unit,
    onVolver: () -> Unit,
    vm: AlmacenFormViewModel = viewModel()
) {
    FormularioGuia(
        titulo = "Registrar merma",
        esMerma = true,
        textoBoton = "Registrar merma",
        vm = vm,
        onListo = onListo,
        onVolver = onVolver
    )
}
