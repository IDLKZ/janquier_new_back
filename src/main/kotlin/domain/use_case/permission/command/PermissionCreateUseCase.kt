package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionCreateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dto: PermissionCDTO): PermissionDTO = tx(
        before = {
            dto.value = dto.resolvedValue
            validateDTO(validator, dto)
        }
    ) {
        val existing = permissionDbSource.countWithFilter(
            filter = PermissionFilter.byValue(dto.value!!)
        )
        if (existing > 0) {
            throw ApiBadRequestException(messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage)
        }
        permissionDbSource.create(
            insertBlock = dto.createEntity(PermissionTable),
            mapper = { it.toPermissionDTO() }
        ) ?: throw ApiInternalException()
    }
}
