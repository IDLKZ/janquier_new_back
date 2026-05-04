package kz.idl.core.di.koin.usecase.permission

import kz.idl.domain.use_case.permission.command.PermissionBulkCreateUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkDeleteUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkRestoreUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkUpdateUseCase
import kz.idl.domain.use_case.permission.command.PermissionCreateUseCase
import kz.idl.domain.use_case.permission.command.PermissionDeleteByIdUseCase
import kz.idl.domain.use_case.permission.command.PermissionRestoreUseCase
import kz.idl.domain.use_case.permission.command.PermissionUpdateUseCase
import kz.idl.domain.use_case.permission.query.PermissionGetAllUseCase
import kz.idl.domain.use_case.permission.query.PermissionGetByIdUseCase
import kz.idl.domain.use_case.permission.query.PermissionPaginationUseCase
import org.koin.core.module.Module

fun Module.permissionUseCaseDiModule() {
    factory { PermissionCreateUseCase(get(), get()) }
    factory { PermissionUpdateUseCase(get(), get()) }
    factory { PermissionDeleteByIdUseCase(get()) }
    factory { PermissionRestoreUseCase(get()) }
    factory { PermissionPaginationUseCase(get()) }
    factory { PermissionGetByIdUseCase(get()) }
    factory { PermissionGetAllUseCase(get()) }
    factory { PermissionBulkCreateUseCase(get(), get()) }
    factory { PermissionBulkUpdateUseCase(get(), get()) }
    factory { PermissionBulkRestoreUseCase(get()) }
    factory { PermissionBulkDeleteUseCase(get()) }
}
