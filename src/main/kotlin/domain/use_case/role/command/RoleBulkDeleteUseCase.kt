package kz.idl.domain.use_case.role.command

import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RoleBulkDeleteUseCase (
    private val roleDbSource: RoleDbSource,
): UseCaseTransaction(){
    operator suspend fun invoke(ids:List<Long>, hardDelete:Boolean = false):Int = tx(){
        roleDbSource.bulkDelete(
            ids = ids,
            hardDelete = hardDelete
        )
    }
}