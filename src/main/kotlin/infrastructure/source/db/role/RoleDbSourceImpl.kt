package kz.idl.infrastructure.source.db.role

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.selectAll

class RoleDbSourceImpl(table: RoleTable) : BaseDbDatasourceImpl<RoleTable>(table), RoleDbSource {

    override fun baseJoinQuery(): Query {
        return table.leftJoin(RolePermissionTable)
            .leftJoin(PermissionTable)
            .selectAll()
    }



}