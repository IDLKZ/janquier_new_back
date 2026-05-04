package kz.idl.domain.use_case.auth_session.query

import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.dto.auth.AuthSessionWithRelationsDTO
import kz.idl.domain.mapper.auth.toAuthSessionWithRelationsGrouped
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.auth.AuthSessionFilter

class AuthSessionPaginationUseCase(
    private val authSessionDbSource: AuthSessionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(
        filter: AuthSessionFilter,
    ): PaginationMetaDTO<AuthSessionWithRelationsDTO> = tx {
        authSessionDbSource.paginate(filter) { rows ->
            rows.toAuthSessionWithRelationsGrouped()
        }
    }
}
