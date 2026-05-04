package kz.idl.domain.use_case.role.query

import kz.idl.domain.dto.role.RoleWithPermissionsDTO
import kz.idl.domain.mapper.role.toRoleWithPermissionGrouped
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter

class RoleGetAllUseCase(
    private val roleDbSource: RoleDbSource
) : UseCaseTransaction() {

    operator suspend fun invoke(filter: RoleFilter): List<RoleWithPermissionsDTO> = tx {
        roleDbSource.findAllWithFilter(
            filter
        ) { rows ->
            rows.toRoleWithPermissionGrouped()
        }
    }
}