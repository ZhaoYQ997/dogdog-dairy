package com.dogdogdiary.server.models

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiError? = null,
) {
    companion object {
        fun <T> ok(data: T): ApiResponse<T> = ApiResponse(success = true, data = data)
    }
}

@Serializable
data class ApiError(
    val code: String,
    val message: String,
)

fun apiError(code: String, message: String): ApiResponse<String> =
    ApiResponse(success = false, error = ApiError(code = code, message = message))

@Serializable
data class HealthResponse(
    val status: String,
    val service: String,
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class JoinCoupleRequest(
    val code: String,
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto,
)

@Serializable
data class MeResponse(
    val user: UserDto,
    val couple: CoupleDto? = null,
    val partner: UserDto? = null,
)

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val displayName: String,
    val coupleId: String? = null,
    val createdAt: String,
)

@Serializable
data class CoupleDto(
    val id: String,
    val createdAt: String,
)

@Serializable
data class InviteResponse(
    val code: String,
    val coupleId: String,
    val expiresAt: String,
)

@Serializable
data class JoinCoupleResponse(
    val couple: CoupleDto,
    val partner: UserDto,
)
