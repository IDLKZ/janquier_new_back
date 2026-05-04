package kz.idl.core.di

import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationEnvironment
import kz.idl.core.config.AppConfig
import kz.idl.core.di.data.configureSerialization
import kz.idl.core.di.koin.appKoinModule
import kz.idl.core.di.plugin.configureApiExceptionHandler
import kz.idl.core.di.plugin.configureCors
import kz.idl.core.di.plugin.configureJwtAuth
import kz.idl.core.di.plugin.configureLocalization
import kz.idl.core.di.plugin.configureRateLimit
import kz.idl.core.di.plugin.configureRouteSecurity
import kz.idl.core.di.plugin.configureSwagger
import kz.idl.core.di.plugin.flywayMigrationModule
import org.koin.ktor.ext.get


fun Application.configureDI(environment: ApplicationEnvironment) {
    appKoinModule(environment)
}

fun Application.configurePlugins() {
    //Cors защита
    configureCors(get())
    //Сериализация
    configureSerialization()
    //Локализация
    configureLocalization()
    //Запускаем миграции
    flywayMigrationModule(get())
    //Swagger
    configureSwagger(get())
    //Настройка ошибок в ответе
    configureApiExceptionHandler(get())
    //Настройка безопасности
    configureRouteSecurity(get())
    //Rate Limitter
    configureRateLimit()
    //
    configureJwtAuth(get<AppConfig>().jwt)

}