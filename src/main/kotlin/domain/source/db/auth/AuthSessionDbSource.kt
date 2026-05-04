package kz.idl.domain.source.db.auth

import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.domain.source.db.BaseDbDatasource

interface AuthSessionDbSource : BaseDbDatasource<AuthSessionTable> {
}