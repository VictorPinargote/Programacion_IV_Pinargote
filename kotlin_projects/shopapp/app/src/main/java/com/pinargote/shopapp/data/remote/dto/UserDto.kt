package com.pinargote.shopapp.data.remote.dto

import com.pinargote.shopapp.data.remote.resolveMediaUrl
import com.google.gson.annotations.SerializedName
import com.pinargote.shopapp.domain.model.User
import com.pinargote.shopapp.domain.model.UserPayload

data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("date_joined") val dateJoined: String,
    @SerializedName("num_orders") val numOrders: Int,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
)

data class UserRequestDto(
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("is_staff") val isStaff: Boolean,
    @SerializedName("is_active") val isActive: Boolean,
    val password: String? = null,
)

data class ToggleActiveResponseDto(
    val message: String,
    @SerializedName("is_active") val isActive: Boolean,
)

data class UserStatsDto(
    val total: Int,
    val active: Int,
    val inactive: Int,
    val staff: Int,
)

// ── Mappers ───────────────────────────────────────────────────

fun UserDto.toDomain() = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    dateJoined = dateJoined,
    numOrders = numOrders,
    avatarUrl = resolveMediaUrl(avatarUrl),
)

fun UserPayload.toRequest() = UserRequestDto(
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    password = password,
)

// userId nulo: envío a todos los usuarios activos que no son staff
data class SendNotificationDto(
    val subject: String,
    val message: String,
    @SerializedName("user_id") val userId: Int? = null,
)

data class NotificationResultDto(
    val detail: String,
    val sent: Int,
    val failed: Int,
)
