package kz.idl.infrastructure.source.db.user

import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.selectAll

class UserDbSourceImpl(table: UserTable = UserTable) : BaseDbDatasourceImpl<UserTable>(table), UserDbSource {
    override fun baseJoinQuery(): Query {
        return table
            .leftJoin(RoleTable).leftJoin(RolePermissionTable).leftJoin(PermissionTable)
            .leftJoin(FileTable)
            .selectAll()
    }
}