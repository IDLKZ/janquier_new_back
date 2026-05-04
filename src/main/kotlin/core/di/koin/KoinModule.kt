package kz.idl.core.di.koin

import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationEnvironment
import io.ktor.server.application.install
import kz.idl.core.di.data.validationModule
import kz.idl.core.di.db.databaseModule
import kz.idl.core.di.koin.cache.cacheModule
import kz.idl.core.di.koin.remote.remoteClientModules
import kz.idl.core.di.koin.service.commonServiceDiContainer
import kz.idl.core.di.koin.usecase.commonUseCaseDiModule
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.appKoinModule(environment: ApplicationEnvironment) {
    install(Koin) {
        //Логирование
        slf4jLogger()
        modules(
            //Конфигурации приложения
            configModule(environment),
            //База данных
            databaseModule,
            //Валидация
            validationModule,
            //Кэш (Caffeine + Redis)
            //Общие сервисы
            commonServiceDiContainer,
            cacheModule,
            //Репозитории БД
            dbSourceDiModule,
            //Remote Сервисы
            remoteClientModules,
            //Use Case
            commonUseCaseDiModule,
        )
    }
}