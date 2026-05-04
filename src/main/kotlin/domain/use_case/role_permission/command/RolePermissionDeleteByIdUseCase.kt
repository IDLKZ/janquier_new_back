package kz.idl.domain.use_case.role_permission.command

import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RolePermissionDeleteByIdUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long): Boolean = tx {
        rolePermissionDbSource.delete(id, hardDelete = true)  // Всегда hardDelete
    }
}
