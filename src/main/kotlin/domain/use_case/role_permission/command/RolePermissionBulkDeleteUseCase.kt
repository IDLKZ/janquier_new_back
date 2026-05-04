package kz.idl.domain.use_case.role_permission.command

import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RolePermissionBulkDeleteUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(ids: List<Long>): Int = tx {
        rolePermissionDbSource.bulkDelete(ids, hardDelete = true)  // Всегда hardDelete
    }
}
