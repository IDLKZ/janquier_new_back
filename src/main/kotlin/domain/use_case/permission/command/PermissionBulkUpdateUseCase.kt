package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.dto.permission.PermissionUDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter
import org.jetbrains.exposed.v1.core.statements.UpdateStatement

class PermissionBulkUpdateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {

    operator suspend fun invoke(dtoList: List<PermissionUDTO>): List<PermissionDTO> = tx(
        before = {
            if (dtoList.isEmpty()) {
                throw ApiBadRequestException()
            }
            dtoList.forEach { dto ->
                dto.data.value = dto.data.resolvedValue
                validateDTO(validator, dto.data)
            }
        }
    ) {
        // Сначала отсечем те которых нет
        val ids: List<Long> = dtoList.map { it.id }
        val idsFilter = PermissionFilter(ids = ids)
        val existingPermissions = permissionDbSource.findAllWithFilter(filter = idsFilter, mapper = { it.map { it.toPermissionDTO() } })
        val existingIds = existingPermissions.map { it.id }
        val onlyExistingIdDto = dtoList.filter { item -> item.id in existingIds }

        // Теперь проверяем только уникальные
        val values = onlyExistingIdDto.map { item -> item.data.value!! }
        val valueFilter = PermissionFilter(values = values)
        val onlyExistingValues = permissionDbSource.findAllWithFilter(
            filter = valueFilter,
            mapper = { it.map { it.toPermissionDTO() } }
        )

        val readyDtos = onlyExistingIdDto.filter { item -> validateUniqueValue(item, onlyExistingValues) }
        val updates = readyDtos.map { dto ->
            dto.id to { it: UpdateStatement ->
                dto.data.applyUpdate(PermissionTable, it)
            }
        }
        permissionDbSource.bulkUpdate(
            updates = updates,
            mapper = { it.toPermissionDTO() }
        )
    }

    private fun validateUniqueValue(item: PermissionUDTO, values: List<PermissionDTO>): Boolean {
        return values.none { permission ->
            permission.value == item.data.resolvedValue && permission.id != item.id
        }
    }
}
