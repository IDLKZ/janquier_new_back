package kz.idl.domain.use_case.permission.command

import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class PermissionDeleteByIdUseCase(
    private val permissionDbSource: PermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long, hardDelete: Boolean = false): Boolean = tx {
        permissionDbSource.delete(id, hardDelete)
    }
}
