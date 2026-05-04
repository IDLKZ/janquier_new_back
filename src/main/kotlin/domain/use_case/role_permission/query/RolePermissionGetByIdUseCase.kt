package kz.idl.domain.use_case.role_permission.query

import kz.idl.core.failures.ApiNotFoundException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionWithRelation
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RolePermissionGetByIdUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long): RolePermissionWithRelationDTO = tx {
        rolePermissionDbSource.findByLongId(
            id = id,
            includeJoin = true,
            showDeleted = null,
            mapper = { it.firstOrNull()?.let { row -> listOf(row.toRolePermissionWithRelation()) } ?: emptyList() }
        ) ?: throw ApiNotFoundException(SharedLocalizedKeys.ErrorNotFoundMessage)
    }
}
