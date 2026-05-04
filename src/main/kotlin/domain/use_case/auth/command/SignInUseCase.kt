package kz.idl.domain.use_case.auth.command

import jakarta.validation.Validator
import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.auth.AuthSessionCDTO
import kz.idl.domain.dto.auth.SignInDTO
import kz.idl.domain.dto.auth.TokenDTO
import kz.idl.domain.dto.meta.MetaDataDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.mapper.auth.toAuthSessionDTO
import kz.idl.domain.mapper.user.toUserDTO
import kz.idl.domain.mapper.user.toUserWithRelationsGrouped
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.source.service.jwt.AppJwtService
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.user.UserFilter

class SignInUseCase(
    private val userDbSource: UserDbSource,
    private val authSessionDbSource: AuthSessionDbSource,
    private val jwtService: AppJwtService,
    private val validator: Validator
) : UseCaseTransaction() {

    suspend operator fun invoke(
        dto: SignInDTO,
        metaDataDTO: MetaDataDTO
    ):TokenDTO = tx(
        before = { validateDTO(validator,dto) }
    ){
        val filter = UserFilter(
            uniqueValue = dto.login,
            includeJoin = true
        )

        val userOnly = userDbSource.findOneByFilter(
            filter,
            mapper = {it.toUserDTO()}
        )
        if (userOnly == null) {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.LoginUserNotFoundMessage
            )
        }
        val verified = jwtService.verifyPassword(dto.password,userOnly.passwordHash?:"-")
        if(!verified){
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.PasswordNotVerifiedMessage
            )
        }
        val userWithData: UserWithRelationsDTO = userDbSource.findByLongId(
            userOnly.id,
            includeJoin = true,
            mapper = {it.toUserWithRelationsGrouped()}
        )?:throw ApiBadRequestException(SharedLocalizedKeys.ErrorNotFoundMessage)
        val authSessionCDTO = AuthSessionCDTO(
            userId = userOnly.id,
            deviceInfo = metaDataDTO.deviceName,
            ipAddress = metaDataDTO.ipAddress,
            expiresAt = jwtService.refreshExpiresAt(),
            isRevoked = false
        )

        val authSession = authSessionDbSource.create(
            insertBlock = authSessionCDTO.createEntity(AuthSessionTable),
            mapper = {it.toAuthSessionDTO()}
        )?:throw ApiInternalException()
        val accessToken = jwtService.generateAccessToken(userWithData,authSession.id)
        val refreshToken = jwtService.generateRefreshToken(userWithData.id,authSession.id)
        TokenDTO(accessToken, refreshToken, jwtService.refreshAccessExpiresAt())
    }

}