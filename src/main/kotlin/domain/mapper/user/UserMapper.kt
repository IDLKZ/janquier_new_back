package kz.idl.domain.mapper.user

import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.dto.user.UserDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.mapper.file.toFileDTO
import kz.idl.domain.mapper.role.toRoleWithPermissionsDTO
import org.jetbrains.exposed.v1.core.ResultRow
import kotlin.collections.component1
import kotlin.collections.component2


fun ResultRow.toUserDTO(): UserDTO{
    return UserDTO(
        id = this[UserTable.id].value,
        roleId = this[UserTable.roleId]?.value,
        imageId = this[UserTable.imageId]?.value,
        firstName = this[UserTable.firstName],
        lastName = this[UserTable.lastName],
        patronymic = this[UserTable.patronymic],
        username = this[UserTable.username],
        phone = this[UserTable.phone],
        email = this[UserTable.email],
        sex = this[UserTable.sex],
        iin = this[UserTable.iin],
        birthDate = this[UserTable.birthDate],
        passwordHash =  this[UserTable.passwordHash],
        isActive = this[UserTable.isActive],
        isVerified = this[UserTable.isVerified],
        createdAt = this[UserTable.createdAt],
        updatedAt = this[UserTable.updatedAt],
        deletedAt = this[UserTable.deletedAt]
    )
}

fun ResultRow.toUserWithRelationsDTO(rows: List<ResultRow>): UserWithRelationsDTO{
    return UserWithRelationsDTO(
        id = this[UserTable.id].value,
        roleId = this[UserTable.roleId]?.value,
        imageId = this[UserTable.imageId]?.value,
        firstName = this[UserTable.firstName],
        lastName = this[UserTable.lastName],
        patronymic = this[UserTable.patronymic],
        username = this[UserTable.username],
        phone = this[UserTable.phone],
        email = this[UserTable.email],
        sex = this[UserTable.sex],
        iin = this[UserTable.iin],
        birthDate = this[UserTable.birthDate],
        isActive = this[UserTable.isActive],
        isVerified = this[UserTable.isVerified],
        role = this.getOrNull(RoleTable.id)?.let {
            this.toRoleWithPermissionsDTO(rows)
        },
        image = this.getOrNull(FileTable.id)?.let { this.toFileDTO() },
        createdAt = this[UserTable.createdAt],
        updatedAt = this[UserTable.updatedAt],
        deletedAt = this[UserTable.deletedAt]
    )
}

fun Iterable<ResultRow>.toListUserDTO() = this.map { it.toUserDTO() }

fun Iterable<ResultRow>.toUserWithRelationsGrouped():List<UserWithRelationsDTO>{
    return groupBy { it[UserTable.id].value }.map { (_, rows) ->
        val first = rows.first()
        first.toUserWithRelationsDTO(rows)
    }
}