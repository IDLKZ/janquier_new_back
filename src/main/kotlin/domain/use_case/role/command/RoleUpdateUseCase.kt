package kz.idl.domain.use_case.role.command

import io.ktor.server.plugins.BadRequestException
import jakarta.validation.Validator
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role.RoleCDTO
import kz.idl.domain.dto.role.RoleDTO
import kz.idl.domain.mapper.role.toRoleDTO
import kz.idl.domain.mapper.role.toRoleWithPermissionGrouped
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter

class RoleUpdateUseCase(
    private val roleDbSource: RoleDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(
        id:Long,
        dto: RoleCDTO
    ): RoleDTO  = tx(
        before = {
            dto.value = dto.resolvedValue
            validateDTO(validator, dto)
        }
    ){
        val existingRole = roleDbSource.findByLongId(id = id, mapper = {it.toRoleWithPermissionGrouped()})
        if(existingRole == null) {
            throw ApiBadRequestException(
                SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }
        val existingValue = roleDbSource.findOneByFilter(
            RoleFilter.byValue(dto.value!!),
            mapper = { it.toRoleDTO() }
        )
        if(existingValue != null && existingValue.id != id) {
            throw ApiBadRequestException(
                SharedLocalizedKeys.ValidationUniqueValueExistMessage
            )
        }
        roleDbSource.update(
            id = id,
            updateBlock = {dto.applyUpdate(RoleTable,this)},
            mapper = {it.toRoleDTO()}
        )?: throw ApiInternalException()
    }
}