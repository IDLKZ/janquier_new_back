package kz.idl.core.di.koin.usecase.auth

import kz.idl.domain.use_case.auth.command.RefreshTokenUseCase
import kz.idl.domain.use_case.auth.command.SignInUseCase
import kz.idl.domain.use_case.auth.query.GetMeUseCase
import org.koin.core.module.Module

fun Module.authDiUseCaseModule() {
    factory {
        SignInUseCase(
            userDbSource = get(),
            authSessionDbSource = get(),
            jwtService = get(),
            validator = get()
        )
    }
    factory {
        RefreshTokenUseCase(
            userDbSource = get(),
            authDbSource = get(),
            jwtService = get(),
            validator = get()
        )
    }
    factory {
        GetMeUseCase(
            userDbSource = get(),
        )
    }
}