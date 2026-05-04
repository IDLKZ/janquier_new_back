package kz.idl.domain.mapper.role_permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.dto.role_permission.RolePermissionDTO
import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.mapper.role.toRoleDTO
import org.jetbrains.exposed.v1.core.ResultRow

fun ResultRow.toRolePermissionDTO(): RolePermissionDTO {
    return RolePermissionDTO(
        id = this[RolePermissionTable.id].value,
        roleId = this[RolePermissionTable.roleId].value,
        permissionId = this[RolePermissionTable.permissionId].value,
    )
}

fun ResultRow.toRolePermissionWithRelation(): RolePermissionWithRelationDTO {
    val permission = this.getOrNull(PermissionTable.id)?.let { this.toPermissionDTO() }
        ?: throw NoSuchElementException("Permission not found in result row")

    val role = this.getOrNull(RoleTable.id)?.let { this.toRoleDTO() }
        ?: throw NoSuchElementException("Role not found in result row")

    return RolePermissionWithRelationDTO(
        id = this[RolePermissionTable.id].value,
        roleId = this[RolePermissionTable.roleId].value,
        permissionId = this[RolePermissionTable.permissionId].value,
        permission = permission,
        role = role,
    )
}