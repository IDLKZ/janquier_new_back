package kz.idl.domain.dto.auth

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.serializers.LocalDateTimeIso8601Serializer
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.domain.dto.BaseCreateDTO
import kz.idl.domain.dto.BaseOneCreateDTO
import kz.idl.domain.dto.BaseUpdateDTO
import kz.idl.domain.dto.user.UserDTO

@Serializable
data class AuthSessionDTO(
    val id: Long,
    val userId: Long,
    val deviceInfo: String?,
    val ipAddress: String?,
    val expiresAt: Long,
    val isRevoked: Boolean,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
)

@Serializable
data class AuthSessionWithRelationsDTO(
    val id: Long,
    val userId: Long,
    val deviceInfo: String?,
    val ipAddress: String?,
    val expiresAt: Long,
    val isRevoked: Boolean,
    val user: UserDTO? = null,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
)

@Serializable
data class AuthSessionCDTO(
    val userId: Long,
    val deviceInfo: String?,
    val ipAddress: String?,
    val expiresAt: Long,
    val isRevoked: Boolean,
): BaseCreateDTO<AuthSessionTable>, BaseUpdateDTO<AuthSessionTable>, BaseOneCreateDTO<AuthSessionTable> {}