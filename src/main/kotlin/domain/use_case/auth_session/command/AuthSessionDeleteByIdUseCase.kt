package kz.idl.domain.use_case.auth_session.command

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.mapper.auth.toAuthSessionWithRelationsGrouped
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class AuthSessionDeleteByIdUseCase(
    private val authSessionDbSource: AuthSessionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long, hardDelete: Boolean = true): Boolean = tx {
        val existingSession = authSessionDbSource.findByLongId(
            id = id,
            mapper = { it.toAuthSessionWithRelationsGrouped() }
        )
        if (existingSession == null) {
            throw ApiBadRequestException(
                SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }
        authSessionDbSource.delete(id = id, hardDelete = hardDelete)
    }
}
