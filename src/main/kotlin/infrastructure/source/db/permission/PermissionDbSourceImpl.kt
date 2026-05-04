package kz.idl.infrastructure.source.db.permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.selectAll

class PermissionDbSourceImpl(table: PermissionTable) : BaseDbDatasourceImpl<PermissionTable>(table), PermissionDbSource {

    override fun baseJoinQuery(): Query {
        return table.leftJoin(RolePermissionTable)
            .leftJoin(RoleTable)
            .selectAll()
    }
}
