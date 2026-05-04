package kz.idl.domain.use_case.role_permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role_permission.RolePermissionCDTO
import kz.idl.domain.dto.role_permission.RolePermissionDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionDTO
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionCreateUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dto: RolePermissionCDTO): RolePermissionDTO = tx(
        before = {
            validateDTO(validator, dto)
        }
    ) {
        // Проверка на дубликат (уже существует связь)
        val existing = rolePermissionDbSource.countWithFilter(
            filter = RolePermissionFilter.byRoleAndPermission(dto.roleId, dto.permissionId)
        )
        if (existing > 0) {
            throw ApiBadRequestException(messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage)
        }

        rolePermissionDbSource.create(
            insertBlock = dto.createEntity(RolePermissionTable),
            mapper = { it.toRolePermissionDTO() }
        ) ?: throw ApiInternalException()
    }
}
