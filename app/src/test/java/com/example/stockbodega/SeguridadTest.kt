package com.example.stockbodega

import com.example.stockbodega.util.Seguridad
import com.example.stockbodega.util.soles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Prueba unitaria: corre en la PC, sin emulador (Run en el ícono verde junto a la clase).
class SeguridadTest {

    @Test
    fun clave_correcta_se_verifica() {
        val guardado = Seguridad.hash("admin123")
        assertTrue(Seguridad.verificar("admin123", guardado))
    }

    @Test
    fun clave_incorrecta_se_rechaza() {
        val guardado = Seguridad.hash("admin123")
        assertFalse(Seguridad.verificar("otraClave", guardado))
    }

    @Test
    fun la_clave_no_se_guarda_en_texto_plano() {
        assertNotEquals("admin123", Seguridad.hash("admin123"))
    }

    @Test
    fun soles_da_dos_decimales() {
        assertEquals("S/ 12.50", 12.5.soles())
    }
}