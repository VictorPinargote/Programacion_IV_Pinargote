package com.pinargote.shopapp.data.remote

import com.pinargote.shopapp.BuildConfig

/**
 * El backend devuelve rutas relativas ("/media/products/x.jpg") y Coil necesita
 * una URL completa. Los archivos cuelgan de la raíz, no de "/api".
 */
fun resolveMediaUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http://") || path.startsWith("https://")) return path
    val origin = BuildConfig.API_BASE_URL.trimEnd('/').removeSuffix("/api")
    return origin + if (path.startsWith("/")) path else "/$path"
}
