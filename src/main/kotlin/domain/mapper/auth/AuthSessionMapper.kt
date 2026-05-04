package kz.idl.domain.mapper.auth

import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.dto.auth.AuthSessionDTO
import kz.idl.domain.dto.auth.AuthSessionWithRelationsDTO
import kz.idl.domain.mapper.user.toUserDTO
import org.jetbrains.exposed.v1.core.ResultRow

fun ResultRow.toAuthSessionDTO() = AuthSessionDTO(
    id = this[AuthSessionTable.id].value,
    userId = this[AuthSessionTable.userId].value,
    deviceInfo = this[AuthSessionTable.deviceInfo],
    ipAddress = this[AuthSessionTable.ipAddress],
    expiresAt = this[AuthSessionTable.expiresAt],
    isRevoked = this[AuthSessionTable.isRevoked],
    createdAt = this[AuthSessionTable.createdAt],
    updatedAt = this[AuthSessionTable.updatedAt],
)

fun ResultRow.toAuthSessionWithRelationsDTO(rows: List<ResultRow>): AuthSessionWithRelationsDTO {
    return AuthSessionWithRelationsDTO(
        id = this[AuthSessionTable.id].value,
        userId = this[AuthSessionTable.userId].value,
        deviceInfo = this[AuthSessionTable.deviceInfo],
        ipAddress = this[AuthSessionTable.ipAddress],
        expiresAt = this[AuthSessionTable.expiresAt],
        isRevoked = this[AuthSessionTable.isRevoked],
        user = this.getOrNull(UserTable.id)?.let { this.toUserDTO() },
        createdAt = this[AuthSessionTable.createdAt],
        updatedAt = this[AuthSessionTable.updatedAt],
    )
}

fun Iterable<ResultRow>.toListAuthSessionDTO() = map { it.toAuthSessionDTO() }

fun Iterable<ResultRow>.toAuthSessionWithRelationsGrouped(): List<AuthSessionWithRelationsDTO> {
    return groupBy { it[AuthSessionTable.id].value }.map { (_, rows) ->
        val first = rows.first()
        first.toAuthSessionWithRelationsDTO(rows)
    }
}
