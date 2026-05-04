package kz.idl.core.di.koin.usecase.auth_session

import kz.idl.domain.use_case.auth_session.command.AuthSessionCreateUseCase
import kz.idl.domain.use_case.auth_session.command.AuthSessionDeleteByIdUseCase
import kz.idl.domain.use_case.auth_session.command.AuthSessionUpdateUseCase
import kz.idl.domain.use_case.auth_session.query.AuthSessionGetByIdUseCase
import kz.idl.domain.use_case.auth_session.query.AuthSessionPaginationUseCase
import org.koin.core.module.Module

fun Module.authSessionDiModule() {
    factory {
        AuthSessionCreateUseCase(
            authSessionDbSource = get(),
            userDbSource = get(),
            validator = get()
        )
    }

    factory {
        AuthSessionUpdateUseCase(
            authSessionDbSource = get(),
            validator = get()
        )
    }

    factory {
        AuthSessionDeleteByIdUseCase(
            authSessionDbSource = get(),
        )
    }

    factory {
        AuthSessionPaginationUseCase(
            authSessionDbSource = get(),
        )
    }

    factory {
        AuthSessionGetByIdUseCase(
            authSessionDbSource = get(),
        )
    }
}