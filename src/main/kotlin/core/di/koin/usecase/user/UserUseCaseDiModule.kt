package kz.idl.core.di.koin.usecase.user

import kz.idl.domain.use_case.user.command.UserCreateUseCase
import kz.idl.domain.use_case.user.command.UserDeleteByIdUseCase
import kz.idl.domain.use_case.user.command.UserUpdateUseCase
import kz.idl.domain.use_case.user.query.UserGetByIdUseCase
import kz.idl.domain.use_case.user.query.UserPaginateUseCase
import org.koin.core.module.Module

fun Module.userUseCaseDiModule() {
    factory { UserCreateUseCase(
        userDbSource = get(),
        roleDbSource = get(),
        fileDbSource = get(),
        fileService = get(),
        jwtService = get(),
        validator = get()
    ) }

    factory { UserPaginateUseCase(
        userDbSource = get(),
    ) }

    factory { UserGetByIdUseCase(
        userDbSource = get(),
    ) }

    factory { UserUpdateUseCase(
        userDbSource = get(),
        roleDbSource = get(),
        fileDbSource = get(),
        fileService = get(),
    ) }

    factory { UserDeleteByIdUseCase(
        userDbSource = get(),
        fileDbSource = get(),
        fileService = get(),
    ) }
}
