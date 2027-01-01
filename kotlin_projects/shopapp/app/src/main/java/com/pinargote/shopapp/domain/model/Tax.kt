package com.pinargote.shopapp.domain.model

/**
 * Tasa de IVA. Repite la del backend porque los pedidos llegan con el total
 * sin impuesto. Para productos se usa siempre el priceWithTax del servidor.
 */
const val TAX_RATE = 0.15
