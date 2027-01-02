package com.pinargote.shopapp.presentation

import com.pinargote.shopapp.domain.model.Order
import com.pinargote.shopapp.domain.model.OrderStatus
import com.pinargote.shopapp.domain.model.Product
import com.pinargote.shopapp.domain.repository.OrderRepository
import com.pinargote.shopapp.presentation.viewmodel.CartViewModel
import com.pinargote.shopapp.presentation.viewmodel.CheckoutState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {

    private val orders = FakeOrderRepository()
    private lateinit var cart: CartViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        cart = CartViewModel(orders)
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun `suma cantidades y totales`() {
        cart.addItem(producto(id = 1, price = 10.0, priceWithTax = 11.5), 2)
        cart.addItem(producto(id = 2, price = 5.0, priceWithTax = 5.75))
        assertEquals(3, cart.totalItems.value)
        assertEquals(25.0, cart.subtotal.value, 0.001)
        assertEquals(28.75, cart.totalWithTax.value, 0.001)
    }

    @Test
    fun `agregar el mismo producto aumenta su cantidad`() {
        cart.addItem(producto(id = 1))
        cart.addItem(producto(id = 1), 2)
        assertEquals(3, cart.items.value.single().quantity)
    }

    @Test
    fun `la cantidad nunca supera el stock`() {
        val producto = producto(id = 1, stock = 3)
        cart.addItem(producto, 5)
        assertEquals(3, cart.items.value.single().quantity)
        cart.addItem(producto)
        assertEquals(3, cart.items.value.single().quantity)
        cart.updateQuantity(1, 4)
        assertEquals(3, cart.items.value.single().quantity)
    }

    @Test
    fun `un producto agotado no entra al carrito`() {
        cart.addItem(producto(id = 1, stock = 0))
        assertTrue(cart.items.value.isEmpty())
    }

    @Test
    fun `bajar la cantidad a cero quita el producto`() {
        cart.addItem(producto(id = 1))
        cart.updateQuantity(1, 0)
        assertTrue(cart.items.value.isEmpty())
    }

    @Test
    fun `no permite confirmar un carrito vacio`() {
        cart.checkout()
        assertEquals(CheckoutState.Error("El carrito está vacío"), cart.checkoutState.value)
        assertTrue(orders.llamadas.isEmpty())
    }

    @Test
    fun `confirmar crea el pedido, agrega los productos y vacia el carrito`() {
        cart.addItem(producto(id = 1), 2)
        cart.checkout()
        assertEquals(listOf("crear", "agregar 1x2", "confirmar"), orders.llamadas)
        assertEquals(CheckoutState.Success(99), cart.checkoutState.value)
        assertTrue(cart.items.value.isEmpty())
    }

    @Test
    fun `si falla un producto se conserva el carrito`() {
        orders.fallaAlAgregar = true
        cart.addItem(producto(id = 1))
        cart.checkout()
        assertTrue(cart.checkoutState.value is CheckoutState.Error)
        assertEquals(1, cart.items.value.size)
        assertEquals(listOf("crear", "agregar 1x1"), orders.llamadas)
    }

    private fun producto(
        id: Int,
        price: Double = 10.0,
        priceWithTax: Double = 11.5,
        stock: Int = 10,
    ) = Product(
        id = id, name = "Producto $id", description = "", price = price, priceWithTax = priceWithTax,
        stock = stock, inStock = stock > 0, isActive = true, imageUrl = null, categoryId = null,
        categoryName = null, createdAt = "", updatedAt = "",
    )
}

private class FakeOrderRepository : OrderRepository {
    val llamadas = mutableListOf<String>()
    var fallaAlAgregar = false

    private val pedido = Order(
        id = 99, username = "cliente", status = OrderStatus.PENDING, total = 0.0,
        numItems = 0, items = emptyList(), createdAt = "", updatedAt = "",
    )

    override suspend fun createOrder(): Result<Order> {
        llamadas += "crear"
        return Result.success(pedido)
    }

    override suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order> {
        llamadas += "agregar ${productId}x$quantity"
        return if (fallaAlAgregar) Result.failure(Exception("Sin stock")) else Result.success(pedido)
    }

    override suspend fun confirmOrder(orderId: Int): Result<Order> {
        llamadas += "confirmar"
        return Result.success(pedido)
    }

    override suspend fun getOrders(page: Int?, status: String?) = Result.success(listOf(pedido) to 1)
    override suspend fun getOrder(id: Int) = Result.success(pedido)
    override suspend fun updateStatus(orderId: Int, status: OrderStatus) = Result.success(pedido)
    override suspend fun getStats() = Result.success(emptyMap<String, Any>())
}
