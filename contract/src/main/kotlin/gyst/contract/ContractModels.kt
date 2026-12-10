package gyst.contract

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val status: String,
)

@Serializable
data class TokenResponse(
    val token: String,
    val userId: String,
)

@Serializable
data class PingDto(
    val id: String,
    val message: String,
    val updatedAt: Long,
)

@Serializable
data class UpsertPingRequest(
    val message: String,
    val updatedAt: Long,
)
