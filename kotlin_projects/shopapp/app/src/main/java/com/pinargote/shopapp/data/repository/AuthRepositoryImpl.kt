package com.pinargote.shopapp.data.repository

import com.pinargote.shopapp.data.remote.dto.PasswordResetConfirmDto
import com.pinargote.shopapp.data.remote.dto.PasswordResetRequestDto
import com.pinargote.shopapp.data.local.TokenDataStore
import com.pinargote.shopapp.data.remote.api.AuthApi
import com.pinargote.shopapp.data.remote.dto.*
import com.pinargote.shopapp.domain.model.LoggedUser
import com.pinargote.shopapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import com.pinargote.shopapp.data.remote.parseApiError

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenDataStore: TokenDataStore,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<LoggedUser> =
        runCatching {
            val response = api.login(LoginRequest(username, password))
            if (!response.isSuccessful) {
                throw parseApiError(response.code(), response.errorBody())
            }
            val body = response.body()!!
            tokenDataStore.saveTokens(body.access, body.refresh)
            tokenDataStore.saveUser(body.userId, body.username, body.email, body.isStaff)
            LoggedUser(body.userId, body.username, body.email, body.isStaff)
        }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser> = runCatching {
        val response = api.register(RegisterRequest(username, email, password, password2))
        if (!response.isSuccessful) {
            throw parseApiError(response.code(), response.errorBody())
        }
        val body = response.body()!!
        tokenDataStore.saveTokens(body.access, body.refresh)
        tokenDataStore.saveUser(body.userId, body.username, body.email, body.isStaff)
        LoggedUser(body.userId, body.username, body.email, body.isStaff)
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        val refresh = tokenDataStore.getRefreshToken()
        if (refresh != null) {
            runCatching { api.logout(LogoutRequest(refresh)) }
        }
        // Con red lenta el usuario pudo entrar de nuevo: esa sesión nueva no se borra.
        if (tokenDataStore.getRefreshToken() == refresh) tokenDataStore.clearSession()
    }

    override suspend fun getStoredUser(): TokenDataStore.UserSnapshot? =
        tokenDataStore.userSnapshot.first()

    override suspend fun isLoggedIn(): Boolean =
        !tokenDataStore.getAccessToken().isNullOrBlank()

    override suspend fun requestReset(email: String): Result<Unit> = runCatching {
        val response = api.requestPasswordReset(PasswordResetRequestDto(email))
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun confirmReset(
        uid: String,
        token: String,
        newPassword: String,
        newPassword2: String,
    ): Result<Unit> = runCatching {
        val response = api.confirmPasswordReset(
            PasswordResetConfirmDto(uid, token, newPassword, newPassword2),
        )
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }
}
