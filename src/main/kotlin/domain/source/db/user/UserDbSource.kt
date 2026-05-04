package kz.idl.domain.source.db.user

import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.source.db.BaseDbDatasource

interface UserDbSource : BaseDbDatasource<UserTable> {
}