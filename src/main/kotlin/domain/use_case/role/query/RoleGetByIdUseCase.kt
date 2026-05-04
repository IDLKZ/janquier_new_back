package kz.idl.domain.use_case.role.query

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role.RoleWithPermissionsDTO
import kz.idl.domain.mapper.role.toRoleWithPermissionGrouped
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RoleGetByIdUseCase(
    private val roleDbSource: RoleDbSource
): UseCaseTransaction() {
    operator suspend fun invoke(
        id:Long,
        includeJoin:Boolean = true,
        showDeleted: Boolean? = null): RoleWithPermissionsDTO = tx(){
        roleDbSource.findByLongId(id = id, mapper = {it.toRoleWithPermissionGrouped()}, includeJoin = includeJoin, showDeleted = showDeleted) ?: throw ApiBadRequestException(
            SharedLocalizedKeys.ErrorNotFoundMessage
        )
    }
}