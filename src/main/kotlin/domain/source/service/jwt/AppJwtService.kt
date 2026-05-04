package kz.idl.domain.source.service.jwt

import kz.idl.domain.dto.auth.ParsedRefreshTokenDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO

interface AppJwtService {

    fun generateAccessToken(
        user: UserWithRelationsDTO,
        sessionId: Long,
    ): String

    fun generateRefreshToken(
        userId: Long,
        sessionId: Long,
    ): String

    fun parseRefreshToken(token: String): ParsedRefreshTokenDTO

    fun refreshExpiresAt(): Long
    fun refreshAccessExpiresAt(): Long

    fun hashPassword(password: String): String

    fun verifyPassword(
        rawPassword: String,
        hashedPassword: String
    ): Boolean
}