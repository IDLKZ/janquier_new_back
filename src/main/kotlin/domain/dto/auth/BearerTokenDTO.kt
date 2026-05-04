package kz.idl.domain.dto.auth

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import kotlinx.serialization.Serializable
import kz.idl.core.shared.constrained.SharedLocalizedKeys

data class ParsedRefreshTokenDTO(val userId: Long, val sessionId: Long)

@Serializable
data class RefreshDTO(
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    val refreshToken: String,
)

@Serializable
data class TokenDTO(
    val accessToken: String,
    val refreshToken: String?,
    val expiresInMs: Long,
)