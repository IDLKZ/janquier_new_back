package kz.idl.infrastructure.source.db.role_permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.selectAll

class RolePermissionDbSourceImpl(table: RolePermissionTable) : BaseDbDatasourceImpl<RolePermissionTable>(table), RolePermissionDbSource {

    override fun baseJoinQuery(): Query {
        return table.leftJoin(RoleTable)
            .leftJoin(PermissionTable)
            .selectAll()
    }
}
