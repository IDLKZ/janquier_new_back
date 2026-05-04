package kz.idl.domain.mapper.role

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.domain.dto.role.RoleDTO
import kz.idl.domain.dto.role.RoleWithPermissionsDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.isNull

fun ResultRow.toRoleDTO(): RoleDTO {
    return RoleDTO(
        id = this[RoleTable.id].value,
        titleRu = this[RoleTable.titleRu],
        titleKk = this[RoleTable.titleKk],
        titleEn = this[RoleTable.titleEn],
        descriptionRu = this[RoleTable.descriptionRu],
        descriptionKk = this[RoleTable.descriptionKk],
        descriptionEn = this[RoleTable.descriptionEn],
        value = this[RoleTable.value],
        isActive = this[RoleTable.isActive],
        canRegister = this[RoleTable.canRegister],
        isSystem = this[RoleTable.isSystem],
        isAdministrative = this[RoleTable.isAdministrative],
        createdAt = this[RoleTable.createdAt],
        updatedAt = this[RoleTable.updatedAt],
        deletedAt = this[RoleTable.deletedAt]
    )
}
fun Iterable<ResultRow>.toRoleRDTOList() = map { it.toRoleDTO() }

fun ResultRow.toRoleWithPermissionsDTO(rows: List<ResultRow>): RoleWithPermissionsDTO {
    return RoleWithPermissionsDTO(
        id = this[RoleTable.id].value,
        titleRu = this[RoleTable.titleRu],
        titleKk = this[RoleTable.titleKk],
        titleEn = this[RoleTable.titleEn],
        value = this[RoleTable.value],
        permissions = rows
            .filter { row ->
                row.getOrNull(PermissionTable.id) != null &&
                        row.getOrNull(PermissionTable.deletedAt) == null
            }
            .map { it.toPermissionDTO() },
        isActive = this[RoleTable.isActive],
        canRegister = this[RoleTable.canRegister],
        isSystem = this[RoleTable.isSystem],
        isAdministrative = this[RoleTable.isAdministrative],
        createdAt = this[RoleTable.createdAt],
        updatedAt = this[RoleTable.updatedAt],
        deletedAt = this[RoleTable.deletedAt]
    )
}

fun Iterable<ResultRow>.toRoleWithPermissionGrouped(): List<RoleWithPermissionsDTO> {
    return groupBy { it[RoleTable.id].value }.map { (_, rows) ->
        val first = rows.first()
        first.toRoleWithPermissionsDTO(rows)
    }
}