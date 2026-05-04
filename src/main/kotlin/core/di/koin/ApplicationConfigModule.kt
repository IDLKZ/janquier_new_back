package kz.idl.core.di.koin

import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationEnvironment
import kz.idl.core.config.AppConfig
import org.koin.core.module.Module
import org.koin.dsl.module

fun Application.configModule(environment: ApplicationEnvironment): Module {
    return module{
        single<ApplicationEnvironment> { environment }
        single { AppConfig.from(environment) }
    }
}