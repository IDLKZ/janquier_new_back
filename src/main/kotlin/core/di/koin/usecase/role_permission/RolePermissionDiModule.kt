package kz.idl.core.di.koin.usecase.role_permission

import kz.idl.domain.use_case.role_permission.command.RolePermissionBulkCreateUseCase
import kz.idl.domain.use_case.role_permission.command.RolePermissionBulkDeleteUseCase
import kz.idl.domain.use_case.role_permission.command.RolePermissionCreateUseCase
import kz.idl.domain.use_case.role_permission.command.RolePermissionDeleteByIdUseCase
import kz.idl.domain.use_case.role_permission.query.RolePermissionGetAllUseCase
import kz.idl.domain.use_case.role_permission.query.RolePermissionGetByIdUseCase
import kz.idl.domain.use_case.role_permission.query.RolePermissionPaginationUseCase
import org.koin.core.module.Module

fun Module.rolePermissionUseCaseDiModule() {
    factory { RolePermissionCreateUseCase(get(), get()) }
    factory { RolePermissionDeleteByIdUseCase(get()) }
    factory { RolePermissionPaginationUseCase(get()) }
    factory { RolePermissionGetByIdUseCase(get()) }
    factory { RolePermissionGetAllUseCase(get()) }
    factory { RolePermissionBulkCreateUseCase(get(), get()) }
    factory { RolePermissionBulkDeleteUseCase(get()) }
}
