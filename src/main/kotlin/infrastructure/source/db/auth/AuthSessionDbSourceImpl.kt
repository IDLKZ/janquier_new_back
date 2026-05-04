package kz.idl.infrastructure.source.db.auth

import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.selectAll

class AuthSessionDbSourceImpl(table: AuthSessionTable = AuthSessionTable) : BaseDbDatasourceImpl<AuthSessionTable>(table),
    AuthSessionDbSource {

    override fun baseJoinQuery(): Query {
        return table
            .innerJoin(UserTable)
            .selectAll()
    }
}
