package com.pinargote.shopapp.domain.repository

import com.pinargote.shopapp.data.local.TokenDataStore
import com.pinargote.shopapp.domain.model.LoggedUser

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<LoggedUser>
    suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser>
    suspend fun logout(): Result<Unit>
    suspend fun getStoredUser(): TokenDataStore.UserSnapshot?
    suspend fun isLoggedIn(): Boolean

    suspend fun requestReset(email: String): Result<Unit>
    suspend fun confirmReset(
        uid: String,
        token: String,
        newPassword: String,
        newPassword2: String,
    ): Result<Unit>
}
