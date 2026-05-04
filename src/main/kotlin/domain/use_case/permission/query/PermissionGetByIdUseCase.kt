package kz.idl.domain.use_case.permission.query

import kz.idl.core.failures.ApiNotFoundException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.mapper.permission.toPermissionWithRelationsDTOList
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class PermissionGetByIdUseCase(
    private val permissionDbSource: PermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long, showDeleted: Boolean? = null, includeJoin: Boolean? = false): PermissionWithRoleDTO = tx {
        permissionDbSource.findByLongId(
            id = id,
            includeJoin = includeJoin,
            showDeleted = showDeleted,
            mapper = { it.toPermissionWithRelationsDTOList() }
        ) ?: throw ApiNotFoundException(SharedLocalizedKeys.ErrorNotFoundMessage)
    }
}
