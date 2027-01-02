package com.pinargote.shopapp.domain

import com.pinargote.shopapp.domain.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderStatusTest {

    @Test
    fun `reconoce todos los estados que envia el backend`() {
        OrderStatus.entries.forEach { assertEquals(it, OrderStatus.fromValue(it.value)) }
    }

    @Test
    fun `un estado desconocido se trata como pendiente`() {
        assertEquals(OrderStatus.PENDING, OrderStatus.fromValue("otro"))
    }
}
