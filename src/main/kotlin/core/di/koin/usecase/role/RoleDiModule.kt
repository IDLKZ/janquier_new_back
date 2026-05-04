package kz.idl.core.di.koin.usecase.role

import kz.idl.domain.use_case.role.command.RoleBulkCreateUseCase
import kz.idl.domain.use_case.role.command.RoleBulkDeleteUseCase
import kz.idl.domain.use_case.role.command.RoleBulkRestoreUseCase
import kz.idl.domain.use_case.role.command.RoleBulkUpdateUseCase
import kz.idl.domain.use_case.role.command.RoleCreateUseCase
import kz.idl.domain.use_case.role.command.RoleDeleteByIdUseCase
import kz.idl.domain.use_case.role.command.RoleRestoreUseCase
import kz.idl.domain.use_case.role.command.RoleUpdateUseCase
import kz.idl.domain.use_case.role.query.RoleGetAllUseCase
import kz.idl.domain.use_case.role.query.RoleGetByIdUseCase
import kz.idl.domain.use_case.role.query.RolePaginationUseCase
import org.koin.core.module.Module

fun Module.roleUseCaseDiModule(){
    factory { RoleCreateUseCase(get(), get()) }
    factory { RoleUpdateUseCase(get(), get()) }
    factory { RoleDeleteByIdUseCase(get()) }
    factory { RoleRestoreUseCase(get()) }
    factory { RolePaginationUseCase(get()) }
    factory { RoleGetByIdUseCase(get()) }
    factory { RoleGetAllUseCase(get()) }
    factory { RoleBulkCreateUseCase(get(),get()) }
    factory { RoleBulkUpdateUseCase(get(),get()) }
    factory { RoleBulkRestoreUseCase(get()) }
    factory { RoleBulkDeleteUseCase(get()) }
}