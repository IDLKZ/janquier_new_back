package kz.idl.domain.use_case.auth_session.command

import jakarta.validation.Validator
import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.auth.AuthSessionCDTO
import kz.idl.domain.dto.auth.AuthSessionDTO
import kz.idl.domain.mapper.auth.toAuthSessionDTO
import kz.idl.domain.mapper.auth.toAuthSessionWithRelationsGrouped
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class AuthSessionCreateUseCase(
    private val authSessionDbSource: AuthSessionDbSource,
    private val userDbSource: UserDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(
        userId: Long,
        dto: AuthSessionCDTO
    ): AuthSessionDTO = tx(
        before = {
            validateDTO(validator, dto)
        }
    ) {
        val existingUser = userDbSource.findByLongId(
            id = userId,
            mapper = { it.toAuthSessionWithRelationsGrouped() },
        )
        if (existingUser == null) {
            throw ApiBadRequestException(
                SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }

        authSessionDbSource.create(
            insertBlock = dto.createEntity(AuthSessionTable),
            mapper = { it.toAuthSessionDTO() }
        ) ?: throw ApiInternalException()
    }
}
