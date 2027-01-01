package com.pinargote.shopapp.domain.model

/**
 * Tasa de IVA. Repite la del backend porque los pedidos llegan con el total
 * sin impuesto. Para productos se usa siempre el priceWithTax del servidor.
 */
const val TAX_RATE = 0.15

/** IVA redondeado a centavos, para que la lista y el detalle muestren el mismo total. */
fun taxOf(subtotal: Double): Double = Math.round(subtotal * TAX_RATE * 100) / 100.0
