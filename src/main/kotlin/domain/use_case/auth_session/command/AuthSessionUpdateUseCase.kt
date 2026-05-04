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
import kz.idl.domain.use_case.base.UseCaseTransaction

class AuthSessionUpdateUseCase(
    private val authSessionDbSource: AuthSessionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(
        id: Long,
        dto: AuthSessionCDTO
    ): AuthSessionDTO = tx(
        before = {
            validateDTO(validator, dto)
        }
    ) {
        val existingSession = authSessionDbSource.findByLongId(
            id = id,
            mapper = { it.toAuthSessionWithRelationsGrouped() }
        )
        if (existingSession == null) {
            throw ApiBadRequestException(
                SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }

        authSessionDbSource.update(
            id = id,
            updateBlock = {
                dto.applyUpdate(
                    table = AuthSessionTable,
                    this
                )
            },
            mapper = { it.toAuthSessionDTO() }
        ) ?: throw ApiInternalException()
    }
}
