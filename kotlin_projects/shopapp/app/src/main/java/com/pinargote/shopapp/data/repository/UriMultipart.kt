package com.pinargote.shopapp.data.repository

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Convierte una imagen de la galería en una parte multipart, leyéndola fuera del hilo principal. */
internal suspend fun Uri.toMultipart(context: Context, fieldName: String): MultipartBody.Part =
    withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(this@toMultipart) ?: "image/jpeg"
        val bytes = resolver.openInputStream(this@toMultipart)?.use { it.readBytes() }
            ?: error("No se pudo leer el archivo seleccionado")
        MultipartBody.Part.createFormData(
            fieldName,
            "upload.${mimeType.substringAfterLast('/')}",
            bytes.toRequestBody(mimeType.toMediaTypeOrNull()),
        )
    }
