package kz.idl.domain.use_case.user.query

import kz.idl.core.failures.ApiNotFoundException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.user.UserDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.mapper.user.toUserDTO
import kz.idl.domain.mapper.user.toUserWithRelationsGrouped
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class UserGetByIdUseCase(
    private val userDbSource: UserDbSource,
): UseCaseTransaction() {

    operator suspend fun invoke(
        id: Long,
        includeJoin: Boolean = false,
        showDeleted: Boolean? = null,
    ): UserWithRelationsDTO = tx{
        userDbSource.findByLongId(
            id=id,
            mapper = {it->it.toUserWithRelationsGrouped()},
            includeJoin = includeJoin,
            showDeleted = showDeleted,
        )?:throw ApiNotFoundException(
            SharedLocalizedKeys.ErrorNotFoundMessage
        )
    }
}
