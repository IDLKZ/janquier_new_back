package kz.idl.core.di.koin.usecase

import kz.idl.core.di.koin.usecase.auth.authDiUseCaseModule
import kz.idl.core.di.koin.usecase.auth_session.authSessionDiModule
import kz.idl.core.di.koin.usecase.file.fileUseCaseDiModule
import kz.idl.core.di.koin.usecase.kff_api.kffApiDiModule
import kz.idl.core.di.koin.usecase.permission.permissionUseCaseDiModule
import kz.idl.core.di.koin.usecase.role.roleUseCaseDiModule
import kz.idl.core.di.koin.usecase.role_permission.rolePermissionUseCaseDiModule
import kz.idl.core.di.koin.usecase.sota.sotaModule
import kz.idl.core.di.koin.usecase.user.userUseCaseDiModule
import org.koin.core.module.Module
import org.koin.dsl.module

val commonUseCaseDiModule: Module = module {
    //Roles
    roleUseCaseDiModule()
    //Permissions
    permissionUseCaseDiModule()
    //Role Permissions
    rolePermissionUseCaseDiModule()
    //Sota
    sotaModule()
    //Kff Api
    kffApiDiModule()
    //File
    fileUseCaseDiModule()
    //User
    userUseCaseDiModule()
    //Auth Session Di Module
    authSessionDiModule()
    //Auth Di Module
    authDiUseCaseModule()
}