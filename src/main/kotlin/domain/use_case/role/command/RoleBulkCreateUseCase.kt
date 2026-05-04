package kz.idl.domain.use_case.role.command
import jakarta.validation.Validator
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.role.RoleCDTO
import kz.idl.domain.dto.role.RoleDTO
import kz.idl.domain.mapper.role.toRoleDTO
import kz.idl.domain.source.db.eachRow
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter

class RoleBulkCreateUseCase (
    private val roleDbSource: RoleDbSource,
    private val validator: Validator
): UseCaseTransaction() {

    operator suspend fun invoke(dtoList:List<RoleCDTO>):List<RoleDTO> = tx(
        before = {
            if(dtoList.isEmpty()){
                throw ApiBadRequestException()
            }
            dtoList.forEach { itemDto ->
                itemDto.value = itemDto.resolvedValue
                validateDTO(validator, itemDto)
             }
        }
    ){
        // Собираем resolvedValue для проверки дублей
        val resolvedValues = dtoList.map { it.resolvedValue }

        // Находим уже существующие
        val existingValues = if (resolvedValues.isNotEmpty()) {
            roleDbSource.findAllWithFilter(
                filter = RoleFilter(values = resolvedValues),
                mapper = eachRow { it.toRoleDTO() }
            ).map { it.value }.toSet()
        } else emptySet()

        // Фильтруем дубли
        val uniqueDtos = dtoList.filterNot { existingValues.contains(it.resolvedValue) }

        if (uniqueDtos.isEmpty()) {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage
            )
        }
        roleDbSource.bulkCreate(
            items = uniqueDtos,
            insertBlock = { dto -> applyMap(dto.bindMap(RoleTable)) },
            mapper = { it.toRoleDTO() }
        )
    }
}