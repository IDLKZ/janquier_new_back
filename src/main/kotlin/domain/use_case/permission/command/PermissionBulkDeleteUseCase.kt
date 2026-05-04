package kz.idl.domain.use_case.permission.command

import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class PermissionBulkDeleteUseCase(
    private val permissionDbSource: PermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(ids: List<Long>, hardDelete: Boolean = false): Int = tx {
        permissionDbSource.bulkDelete(ids, hardDelete)
    }
}
