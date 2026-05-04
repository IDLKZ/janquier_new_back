package kz.idl.domain.use_case.role.command

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.mapper.role.toRoleWithPermissionGrouped
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RoleRestoreUseCase (
    private val roleDbSource: RoleDbSource
): UseCaseTransaction() {
    operator suspend fun invoke(id:Long): Boolean = tx(){
        val existingRole = roleDbSource.findByLongId(
            id,
            showDeleted = true,
            mapper = {
                it.toRoleWithPermissionGrouped()
            }
        )
        if(existingRole == null) {
            throw ApiBadRequestException(
                SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }
        roleDbSource.restore(id)
    }
}