package kz.idl.domain.use_case.permission.query

import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.mapper.permission.toPermissionWithRelationsDTOList
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionPaginationUseCase(
    private val permissionDbSource: PermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(filter: PermissionFilter): PaginationMetaDTO<PermissionWithRoleDTO> = tx {
        permissionDbSource.paginate(
            filter = filter,
            mapper = { it.toPermissionWithRelationsDTOList() }
        )
    }
}
