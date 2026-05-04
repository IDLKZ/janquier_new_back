package kz.idl.core.db.table.role_permission

import kz.idl.core.db.table.BasicLongTable
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.shared.TableNameSharedConstraints
import org.jetbrains.exposed.v1.core.ReferenceOption

object RolePermissionTable : BasicLongTable(TableNameSharedConstraints.ROLE_PERMISSIONS_TABLE_NAME) {
    val roleId = reference("role_id", RoleTable, onDelete = ReferenceOption.CASCADE, onUpdate = ReferenceOption.CASCADE)
    val permissionId = reference("permission_id", PermissionTable, onDelete = ReferenceOption.CASCADE, onUpdate = ReferenceOption.CASCADE)
    init {
        index(false,roleId)
        index(false,permissionId)
        uniqueIndex(permissionId,roleId)
    }
}