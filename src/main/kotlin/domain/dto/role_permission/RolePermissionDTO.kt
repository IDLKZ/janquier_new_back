package kz.idl.domain.dto.role_permission

import jakarta.validation.constraints.NotNull
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.BaseCreateDTO
import kz.idl.domain.dto.BaseOneCreateDTO
import kz.idl.domain.dto.BaseUpdateDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.dto.role.RoleDTO

@Serializable
data class RolePermissionDTO(
    val id: Long,
    val permissionId: Long,
    val roleId: Long
)

@Serializable
data class RolePermissionWithRelationDTO(
    val id: Long,
    val permissionId: Long,
    val roleId: Long,
    val role: RoleDTO,
    val permission: PermissionDTO,
)

@Serializable
data class RolePermissionCDTO(
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    val roleId: Long,
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    val permissionId: Long,
) : BaseCreateDTO<RolePermissionTable>, BaseUpdateDTO<RolePermissionTable>, BaseOneCreateDTO<RolePermissionTable>

