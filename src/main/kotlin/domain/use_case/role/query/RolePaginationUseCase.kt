package kz.idl.domain.use_case.role.query

import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.dto.role.RoleWithPermissionsDTO
import kz.idl.domain.mapper.role.toRoleWithPermissionGrouped
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter

class RolePaginationUseCase(
    private val roleDbSource: RoleDbSource
): UseCaseTransaction() {
    operator suspend fun invoke(
        filter: RoleFilter,
    ): PaginationMetaDTO<RoleWithPermissionsDTO> = tx {
        roleDbSource.paginate(filter){
                rows->rows.toRoleWithPermissionGrouped()
        }
    }
}