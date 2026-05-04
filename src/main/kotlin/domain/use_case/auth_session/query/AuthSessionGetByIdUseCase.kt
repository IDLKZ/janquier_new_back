package kz.idl.domain.use_case.auth_session.query

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.auth.AuthSessionWithRelationsDTO
import kz.idl.domain.mapper.auth.toAuthSessionWithRelationsDTO
import kz.idl.domain.mapper.auth.toAuthSessionWithRelationsGrouped
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class AuthSessionGetByIdUseCase(
    private val authSessionDbSource: AuthSessionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(
        id: Long,
        includeJoin: Boolean = true
    ): AuthSessionWithRelationsDTO = tx() {
        authSessionDbSource.findByLongId(
            id = id,
            includeJoin = includeJoin,
            mapper = { it.toAuthSessionWithRelationsGrouped() }
        ) ?: throw ApiBadRequestException(
            SharedLocalizedKeys.ErrorNotFoundMessage
        )
    }
}
