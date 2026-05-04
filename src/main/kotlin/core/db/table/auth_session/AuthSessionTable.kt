package kz.idl.core.db.table.auth_session

import kz.idl.core.db.table.BasicLongTable
import kz.idl.core.db.table.shared.TableNameSharedConstraints
import kz.idl.core.db.table.user.UserTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

object AuthSessionTable : BasicLongTable(TableNameSharedConstraints.AUTH_SESSION_TABLE_NAME) {
    val userId     = reference("user_id", UserTable, onDelete = ReferenceOption.CASCADE)
    val deviceInfo = varchar("device_info", t.VARCHAR_SIZE).nullable() // User-Agent
    val ipAddress  = varchar("ip_address", t.VARCHAR_SIZE).nullable()
    val expiresAt  = long("expires_at")
    val isRevoked  = bool("is_revoked").default(false)
}