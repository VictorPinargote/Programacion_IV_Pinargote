package com.pinargote.shopapp.data

import com.pinargote.shopapp.data.remote.parseApiError
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiErrorTest {

    private fun parse(status: Int, body: String) = parseApiError(status, body.toResponseBody())

    @Test
    fun `usa el mensaje de detail`() {
        val error = parse(401, """{"detail": "Credenciales incorrectas"}""")
        assertEquals(401, error.status)
        assertEquals("Credenciales incorrectas", error.message)
    }

    @Test
    fun `usa el mensaje de error de negocio`() {
        assertEquals("Stock insuficiente", parse(400, """{"error": "Stock insuficiente"}""").message)
    }

    @Test
    fun `conserva los errores de cada campo`() {
        val error = parse(400, """{"email": ["Correo en uso"], "username": ["Usuario en uso"]}""")
        assertEquals("Correo en uso", error.message)
        assertEquals(listOf("Usuario en uso"), error.fieldErrors["username"])
    }

    @Test
    fun `no muestra HTML ni respuestas vacias al usuario`() {
        val esperado = "El servidor tuvo un problema. Intenta más tarde."
        assertEquals(esperado, parse(500, "<html>Error</html>").message)
        assertEquals(esperado, parse(502, "").message)
        assertEquals(esperado, parseApiError(503, null).message)
        assertTrue(parse(500, "<html>Error</html>").fieldErrors.isEmpty())
    }
}
