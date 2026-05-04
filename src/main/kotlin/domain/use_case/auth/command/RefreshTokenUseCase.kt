package kz.idl.domain.use_case.auth.command

import jakarta.validation.Validator
import kz.idl.core.failures.ApiUnauthorizedException
import kz.idl.domain.dto.auth.RefreshDTO
import kz.idl.domain.dto.auth.TokenDTO
import kz.idl.domain.mapper.auth.toAuthSessionDTO
import kz.idl.domain.mapper.user.toUserWithRelationsGrouped
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.source.service.jwt.AppJwtService
import kz.idl.domain.use_case.base.UseCaseTransaction

class RefreshTokenUseCase(
    private val userDbSource: UserDbSource,
    private val authDbSource: UserDbSource,
    private val jwtService: AppJwtService,
    private val validator: Validator,
) : UseCaseTransaction() {

    suspend operator fun invoke(dto: RefreshDTO): TokenDTO = tx(
        before = { validateDTO(validator, dto) }
    ) {
        val parsed = jwtService.parseRefreshToken(dto.refreshToken)

        val session = authDbSource.findByLongId(
            id = parsed.sessionId,
        ) { rows -> rows.map { it.toAuthSessionDTO() } }
            ?: throw ApiUnauthorizedException()

        if (session.isRevoked) throw ApiUnauthorizedException()

        val user = userDbSource.findByLongId(
            id = parsed.userId,
            includeJoin = true,
        ) { rows -> rows.toUserWithRelationsGrouped() }
            ?: throw ApiUnauthorizedException()

        val accessToken = jwtService.generateAccessToken(user, session.id)
        TokenDTO(
            accessToken = accessToken,
            refreshToken = dto.refreshToken,
            expiresInMs = jwtService.refreshAccessExpiresAt(),
        )
    }
}