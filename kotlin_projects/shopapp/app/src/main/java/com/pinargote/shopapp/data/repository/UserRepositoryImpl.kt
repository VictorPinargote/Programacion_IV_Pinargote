package com.pinargote.shopapp.data.repository

import com.pinargote.shopapp.data.remote.dto.SendNotificationDto
import com.pinargote.shopapp.domain.model.NotificationResult
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import android.net.Uri
import com.pinargote.shopapp.data.remote.api.UserApi
import com.pinargote.shopapp.data.remote.dto.UserRequestDto
import com.pinargote.shopapp.data.remote.dto.toDomain
import com.pinargote.shopapp.data.remote.dto.toRequest
import com.pinargote.shopapp.domain.model.User
import com.pinargote.shopapp.domain.model.UserPayload
import com.pinargote.shopapp.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton
import com.pinargote.shopapp.data.remote.parseApiError

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val api: UserApi,
    @ApplicationContext private val context: Context,
) : UserRepository {

    override suspend fun getUsers(
        search: String?,
        isStaff: Boolean?,
        isActive: Boolean?,
        page: Int?,
    ): Result<Pair<List<User>, Int>> = runCatching {
        val response = api.getUsers(search, isStaff, isActive, page)
        if (response.isSuccessful) {
            val body = response.body()!!
            Pair(body.results.map { it.toDomain() }, body.count)
        } else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun getUser(id: Int): Result<User> = runCatching {
        val response = api.getUser(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun createUser(payload: UserPayload): Result<User> = runCatching {
        val response = api.createUser(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun updateUser(id: Int, payload: UserPayload): Result<User> = runCatching {
        val response = api.updateUser(id, payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun deleteUser(id: Int): Result<Unit> = runCatching {
        val response = api.deleteUser(id)
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun toggleActive(id: Int): Result<Boolean> = runCatching {
        val response = api.toggleActive(id)
        if (response.isSuccessful) response.body()!!.isActive
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun getStats(): Result<Map<String, Int>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf(
                "total" to s.total,
                "active" to s.active,
                "inactive" to s.inactive,
                "staff" to s.staff,
            )
        } else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun getProfile(): Result<User> = runCatching {
        val response = api.getProfile()
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun uploadAvatar(uri: Uri): Result<String> = runCatching {
        val response = api.uploadAvatar(uri.toMultipart(context, fieldName = "avatar"))
        if (response.isSuccessful) {
            response.body()?.toDomain()?.avatarUrl ?: error("El servidor no devolvió una URL de avatar")
        } else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun sendNotification(
        subject: String,
        message: String,
        userId: Int?,
    ): Result<NotificationResult> = runCatching {
        val response = api.sendNotification(SendNotificationDto(subject, message, userId))
        if (response.isSuccessful) {
            val dto = response.body()!!
            NotificationResult(dto.detail, dto.sent, dto.failed)
        } else throw parseApiError(response.code(), response.errorBody())
    }
}
