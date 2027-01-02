package com.pinargote.shopapp.data

import com.google.gson.Gson
import com.pinargote.shopapp.data.remote.dto.OrderDto
import com.pinargote.shopapp.data.remote.dto.ProductDto
import com.pinargote.shopapp.data.remote.dto.toDomain
import com.pinargote.shopapp.data.remote.resolveMediaUrl
import com.pinargote.shopapp.domain.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    private val gson = Gson()

    @Test
    fun `convierte el producto del backend al modelo de dominio`() {
        val json = """
            {"id": 7, "name": "Cafetera", "description": "Cafetera de goteo", "price": "45.50",
             "price_with_tax": 52.33, "stock": 4, "in_stock": true, "is_active": true,
             "image_url": null, "category": {"id": 2, "name": "Hogar"},
             "created_at": "2026-12-31T05:00:00Z", "updated_at": "2026-12-31T05:00:00Z"}
        """
        val product = gson.fromJson(json, ProductDto::class.java).toDomain()
        assertEquals(45.50, product.price, 0.0)
        assertEquals(52.33, product.priceWithTax, 0.0)
        assertEquals(2, product.categoryId)
        assertEquals("Hogar", product.categoryName)
        assertNull(product.imageUrl)
    }

    @Test
    fun `convierte el pedido con sus productos`() {
        val json = """
            {"id": 3, "username": "cliente", "status": "shipped", "total": "91.00", "num_items": 2,
             "items": [{"id": 1, "product": {"id": 7, "name": "Cafetera", "price": "45.50",
                        "stock": 4, "is_active": true},
                        "quantity": 2, "unit_price": "45.50", "subtotal": 91.0}],
             "created_at": "2026-12-31T05:00:00Z", "updated_at": "2026-12-31T05:00:00Z"}
        """
        val order = gson.fromJson(json, OrderDto::class.java).toDomain()
        assertEquals(OrderStatus.SHIPPED, order.status)
        assertEquals(91.0, order.total, 0.0)
        assertEquals(7, order.items.single().productId)
        assertEquals(45.50, order.items.single().unitPrice, 0.0)
    }

    @Test
    fun `completa las rutas relativas de las imagenes`() {
        val url = resolveMediaUrl("/media/products/x.jpg")!!
        assertTrue(url.startsWith("http"))
        assertTrue(url.endsWith("/media/products/x.jpg"))
        assertFalse(url.contains("/api/"))
    }

    @Test
    fun `respeta las URL completas y las imagenes vacias`() {
        assertEquals("https://cdn.test/x.jpg", resolveMediaUrl("https://cdn.test/x.jpg"))
        assertNull(resolveMediaUrl(null))
        assertNull(resolveMediaUrl(""))
    }
}
