package kz.idl

import io.ktor.server.application.*
import kz.idl.core.di.configureDI
import kz.idl.core.di.configurePlugins

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    //Центральная точка DI
    configureDI(environment)
    //Плагины
    configurePlugins()
    //Роутизация
    configureRouting()
    monitor.subscribe(ApplicationStopped) {
        // Действия при закрытии
    }
}
