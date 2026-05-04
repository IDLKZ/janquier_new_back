package kz.idl.domain.use_case.role.command

import jakarta.validation.Validator
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role.RoleCDTO
import kz.idl.domain.dto.role.RoleDTO
import kz.idl.domain.mapper.role.toRoleDTO
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role.RoleFilter

class RoleCreateUseCase(
    private val roleDbSource: RoleDbSource,
    private val validator: Validator
): UseCaseTransaction() {
    operator suspend fun invoke(dto: RoleCDTO): RoleDTO  = tx (
        before = {
            dto.value = dto.resolvedValue
            validateDTO(validator,dto)
        }){
            val existing = roleDbSource.countWithFilter(
                filter = RoleFilter.byValue(dto.value!!)
            )
            if(existing > 0){
                throw ApiBadRequestException(messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage)
            }
            roleDbSource.create(
                insertBlock = dto.createEntity(RoleTable),
                mapper = {it.toRoleDTO()}
            ) ?: throw ApiInternalException()

        }
}