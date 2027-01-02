package com.pinargote.shopapp.presentation

import com.pinargote.shopapp.presentation.components.formatDate
import com.pinargote.shopapp.presentation.components.formatPrice
import com.pinargote.shopapp.presentation.ui.admin.categories.toSlug
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.TimeZone

class FormattersTest {

    private val original = TimeZone.getDefault()

    @Before
    fun usarHoraDeEcuador() = TimeZone.setDefault(TimeZone.getTimeZone("America/Guayaquil"))

    @After
    fun restaurarZona() = TimeZone.setDefault(original)

    @Test
    fun `muestra el precio con dos decimales`() {
        assertEquals("$5.00", formatPrice(5.0))
        assertEquals("$1234.50", formatPrice(1234.5))
    }

    @Test
    fun `convierte la fecha UTC a la hora local`() {
        // 02:30 UTC del 5 de enero son las 21:30 del día 4 en Ecuador.
        val fecha = formatDate("2026-01-05T02:30:00Z", withTime = true)
        assertTrue(fecha, fecha.startsWith("04"))
        assertTrue(fecha, fecha.endsWith("21:30"))
    }

    @Test
    fun `una fecha invalida no cierra la app`() {
        assertEquals("sin fecha", formatDate("sin fecha"))
    }

    @Test
    fun `genera el slug sin tildes ni simbolos`() {
        assertEquals("electronica-y-hogar", "Electrónica y Hogar".toSlug())
        assertEquals("ninos", "¡Niños!".toSlug())
    }
}
