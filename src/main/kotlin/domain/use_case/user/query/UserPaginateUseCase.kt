package kz.idl.domain.use_case.user.query

import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.mapper.user.toUserWithRelationsGrouped
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.user.UserFilter

class UserPaginateUseCase(
    private val userDbSource: UserDbSource
): UseCaseTransaction() {

    suspend operator fun invoke(
        filter: UserFilter
    ): PaginationMetaDTO<UserWithRelationsDTO> = tx{
        userDbSource.paginate(
            filter = filter,
            mapper = {it.toUserWithRelationsGrouped()}
        )
    }

}