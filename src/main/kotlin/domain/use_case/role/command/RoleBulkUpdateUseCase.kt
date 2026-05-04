package kz.idl.domain.use_case.role.command

import jakarta.validation.Validator
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.domain.dto.role.RoleDTO
import kz.idl.domain.dto.role.RoleUDTO
import kz.idl.domain.mapper.role.toRoleDTO
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter
import org.jetbrains.exposed.v1.core.statements.UpdateStatement

class RoleBulkUpdateUseCase(
    private val roleDbSource: RoleDbSource,
    private val validator: Validator
) : UseCaseTransaction() {

    operator suspend fun invoke(dtoList:List<RoleUDTO>):List<RoleDTO> = tx(
        before = {
            if(dtoList.isEmpty()){
                throw ApiBadRequestException()
            }
            dtoList.forEach {
                dto->
                dto.data.value = dto.data.resolvedValue
                validateDTO(validator,dto)
            }
        }
    ){
        //Сначала отсечем те которых нет
        val ids:List<Long> = dtoList.map { it.id }
        val idsFilter = RoleFilter(
            roleIds =ids
        )
        val existingRoles = roleDbSource.findAllWithFilter(filter = idsFilter, mapper = {it.map { it.toRoleDTO() }})
        val existingIds = existingRoles.map { it.id }
        val onlyExistingIdDto = dtoList.filter{item->item.id in existingIds}
        //Теперь проверяем только уникальные
        val values = onlyExistingIdDto.map { item->item.data.value!! }
        val valueFilter = RoleFilter(
            values = values
        )
        val onlyExistingValues = roleDbSource.findAllWithFilter(
            filter = valueFilter,
            mapper = {it.map { it.toRoleDTO() }}
        )

        val readyDtos = onlyExistingIdDto.filter { item -> validateUniqueValue(item,onlyExistingValues) }
        val updates = readyDtos.map { dto ->
            dto.id to { it: UpdateStatement ->
                dto.data.applyUpdate(RoleTable, it)
            }
        }
        roleDbSource.bulkUpdate(
            updates =updates,
            mapper ={it.toRoleDTO()}
        )

    }


    private fun validateUniqueValue(item: RoleUDTO, values: List<RoleDTO>):Boolean {
        return values.none { role ->
            role.value == item.data.resolvedValue && role.id != item.id
        }
    }
}