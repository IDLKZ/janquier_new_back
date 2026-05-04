package kz.idl.domain.mapper.permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.mapper.role.toRoleDTO
import org.jetbrains.exposed.v1.core.ResultRow

fun ResultRow.toPermissionDTO() = PermissionDTO(
    id = this[PermissionTable.id].value,
    titleRu = this[PermissionTable.titleRu],
    titleKk = this[PermissionTable.titleKk],
    titleEn = this[PermissionTable.titleEn],
    value = this[PermissionTable.value],
    createdAt = this[PermissionTable.createdAt],
    updatedAt = this[PermissionTable.updatedAt],
    deletedAt = this[PermissionTable.deletedAt]
)

fun Iterable<ResultRow>.toPermissionList() = map { it.toPermissionDTO() }

fun Iterable<ResultRow>.toPermissionWithRelationsDTOList(): List<PermissionWithRoleDTO> {
    return groupBy { it[PermissionTable.id].value }.map { (_, rows) ->
        val first = rows.first()
        PermissionWithRoleDTO(
            id = first[PermissionTable.id].value,
            titleRu = first[PermissionTable.titleRu],
            titleKk = first[PermissionTable.titleKk],
            titleEn = first[PermissionTable.titleEn],
            value = first[PermissionTable.value],
            roles = rows
                .filter { it.getOrNull(RoleTable.id) != null }
                .map { it.toRoleDTO() }
                .ifEmpty { null },
            createdAt = first[PermissionTable.createdAt],
            updatedAt = first[PermissionTable.updatedAt],
        )
    }
}