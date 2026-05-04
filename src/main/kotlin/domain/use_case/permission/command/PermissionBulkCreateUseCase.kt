package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.eachRow
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionBulkCreateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dtoList: List<PermissionCDTO>): List<PermissionDTO> = tx(
        before = {
            if (dtoList.isEmpty()) {
                throw ApiBadRequestException()
            }
            dtoList.forEach { itemDto ->
                itemDto.value = itemDto.resolvedValue
                validateDTO(validator, itemDto)
            }
        }
    ) {
        val resolvedValues = dtoList.map { it.resolvedValue }

        val existingValues = if (resolvedValues.isNotEmpty()) {
            permissionDbSource.findAllWithFilter(
                filter = PermissionFilter(values = resolvedValues),
                mapper = eachRow { it.toPermissionDTO() }
            ).map { it.value }.toSet()
        } else emptySet()

        val uniqueDtos = dtoList.filterNot { existingValues.contains(it.resolvedValue) }

        if (uniqueDtos.isEmpty()) {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage
            )
        }
        permissionDbSource.bulkCreate(
            items = uniqueDtos,
            insertBlock = { dto -> applyMap(dto.bindMap(PermissionTable)) },
            mapper = { it.toPermissionDTO() }
        )
    }
}
