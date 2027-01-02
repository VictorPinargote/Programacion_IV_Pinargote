package com.pinargote.shopapp.domain

import com.pinargote.shopapp.domain.model.taxOf
import org.junit.Assert.assertEquals
import org.junit.Test

class TaxTest {

    @Test
    fun `calcula el quince por ciento del subtotal`() {
        assertEquals(15.0, taxOf(100.0), 0.0)
        assertEquals(0.0, taxOf(0.0), 0.0)
    }

    @Test
    fun `redondea el IVA a centavos`() {
        // 19.99 * 0.15 = 2.9985
        assertEquals(3.0, taxOf(19.99), 0.0)
        // 33.33 * 0.15 = 4.9995
        assertEquals(5.0, taxOf(33.33), 0.0)
    }
}
