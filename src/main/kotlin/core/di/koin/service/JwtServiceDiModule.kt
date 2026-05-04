package kz.idl.core.di.koin.service

import kz.idl.core.config.AppConfig
import kz.idl.domain.source.service.jwt.AppJwtService
import kz.idl.infrastructure.source.service.jwt.AppJwtServiceImpl
import org.koin.dsl.module

val jwtServiceModule = module {
    single<AppJwtService>{
        AppJwtServiceImpl(
            get<AppConfig>().jwt
        )
    }
}