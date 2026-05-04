package kz.idl.core.di.koin

import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.source.db.auth.AuthSessionDbSource
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.infrastructure.source.db.auth.AuthSessionDbSourceImpl
import kz.idl.infrastructure.source.db.file.FileDbSourceImpl
import kz.idl.infrastructure.source.db.permission.PermissionDbSourceImpl
import kz.idl.infrastructure.source.db.role.RoleDbSourceImpl
import kz.idl.infrastructure.source.db.role_permission.RolePermissionDbSourceImpl
import kz.idl.infrastructure.source.db.user.UserDbSourceImpl
import org.koin.dsl.module

val dbSourceDiModule = module {
    single<RoleDbSource> { RoleDbSourceImpl(RoleTable) }
    single<PermissionDbSource> { PermissionDbSourceImpl(PermissionTable) }
    single<RolePermissionDbSource> { RolePermissionDbSourceImpl(RolePermissionTable) }
    single<FileDbSource> { FileDbSourceImpl(FileTable) }
    single<UserDbSource> { UserDbSourceImpl(UserTable) }
    single<AuthSessionDbSource> { AuthSessionDbSourceImpl() }
}