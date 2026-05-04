package kz.idl.core.di.koin.service

import org.koin.dsl.module

val commonServiceDiContainer = module {
    includes(
        fileServiceDiModule,
        jwtServiceModule,
    )
}