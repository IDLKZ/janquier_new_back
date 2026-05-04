package kz.idl.domain.use_case.role.command

import kz.idl.domain.mapper.role.toRoleRDTOList
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter

class RoleBulkRestoreUseCase (
    private val roleDbSource: RoleDbSource
): UseCaseTransaction() {
    operator suspend fun invoke(ids:List<Long>):Int = tx {
        val filter = RoleFilter(
            roleIds = ids,
            showDeleted = true
        )
        val existingIds = roleDbSource.findAllWithFilter(
            filter=filter,
            mapper = {it.toRoleRDTOList()}
        )
        val actualIds = existingIds.map { it.id }
        roleDbSource.bulkRestore(ids=actualIds)

    }

}