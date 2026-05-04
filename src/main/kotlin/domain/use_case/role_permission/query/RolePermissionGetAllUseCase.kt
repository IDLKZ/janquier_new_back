package kz.idl.domain.use_case.role_permission.query

import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionWithRelation
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionGetAllUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(filter: RolePermissionFilter): List<RolePermissionWithRelationDTO> = tx {
        rolePermissionDbSource.findAllWithFilter(
            filter = filter,
            mapper = { it.map { row -> row.toRolePermissionWithRelation() } }
        )
    }
}
