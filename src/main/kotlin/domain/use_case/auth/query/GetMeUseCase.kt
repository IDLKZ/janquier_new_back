package kz.idl.domain.use_case.auth.query

import kz.idl.core.failures.ApiUnauthorizedException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.mapper.user.toUserWithRelationsGrouped
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class GetMeUseCase(
    private val userDbSource: UserDbSource,
) : UseCaseTransaction() {

    suspend operator fun invoke(userId: Long): UserWithRelationsDTO = tx {
        userDbSource.findByLongId(
            id = userId,
            includeJoin = true,
            mapper = { it.toUserWithRelationsGrouped() }
        ) ?: throw ApiUnauthorizedException(SharedLocalizedKeys.ErrorUnauthorizedMessage)
    }
}
