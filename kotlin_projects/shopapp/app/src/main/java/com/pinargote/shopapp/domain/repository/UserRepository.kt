package com.pinargote.shopapp.domain.repository

import android.net.Uri
import com.pinargote.shopapp.domain.model.User
import com.pinargote.shopapp.domain.model.UserPayload

interface UserRepository {
    suspend fun getUsers(
        search: String? = null,
        isStaff: Boolean? = null,
        isActive: Boolean? = null,
        page: Int? = null,
    ): Result<Pair<List<User>, Int>>
    suspend fun getUser(id: Int): Result<User>
    suspend fun createUser(payload: UserPayload): Result<User>
    suspend fun updateUser(id: Int, payload: UserPayload): Result<User>
    suspend fun deleteUser(id: Int): Result<Unit>
    suspend fun toggleActive(id: Int): Result<Boolean>
    suspend fun getStats(): Result<Map<String, Int>>

    /** Perfil del usuario autenticado. */
    suspend fun getProfile(): Result<User>

    /** Sube el avatar y devuelve su URL absoluta. */
    suspend fun uploadAvatar(uri: Uri): Result<String>
}
