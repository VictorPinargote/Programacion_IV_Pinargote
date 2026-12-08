package com.ute.techdash.utils

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object PermisosHelper {
    fun tienePermiso(context: Context, permiso: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED
    }
}
