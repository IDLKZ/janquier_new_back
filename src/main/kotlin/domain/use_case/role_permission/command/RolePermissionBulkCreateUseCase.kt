package kz.idl.domain.use_case.role_permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.role_permission.RolePermissionCDTO
import kz.idl.domain.dto.role_permission.RolePermissionDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionDTO
import kz.idl.domain.source.db.eachRow
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionBulkCreateUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dtoList: List<RolePermissionCDTO>): List<RolePermissionDTO> = tx(
        before = {
            if (dtoList.isEmpty()) {
                throw ApiBadRequestException()
            }
            dtoList.forEach { validateDTO(validator, it) }
        }
    ) {
        // Проверка на дубликаты
        val existing = rolePermissionDbSource.findAllWithFilter(
            filter = RolePermissionFilter(
                roleIds = dtoList.map { it.roleId },
                permissionIds = dtoList.map { it.permissionId }
            ),
            mapper = eachRow { it.toRolePermissionDTO() }
        )

        val existingPairs = existing.map { it.roleId to it.permissionId }.toSet()

        // Фильтруем дубликаты
        val uniqueDtos = dtoList.filterNot { dto ->
            dto.roleId to dto.permissionId in existingPairs
        }

        // Проверяем на дубликаты внутри входного списка
        val inputPairs = mutableSetOf<Pair<Long, Long>>()
        val finalDtos = uniqueDtos.filter { dto ->
            val pair = dto.roleId to dto.permissionId
            if (pair in inputPairs) {
                false
            } else {
                inputPairs.add(pair)
                true
            }
        }

        if (finalDtos.isEmpty()) {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage
            )
        }

        rolePermissionDbSource.bulkCreate(
            items = finalDtos,
            insertBlock = { dto -> applyMap(dto.bindMap(RolePermissionTable)) },
            mapper = { it.toRolePermissionDTO() }
        )
    }
}
