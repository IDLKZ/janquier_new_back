package kz.idl.presentation.controller

import io.ktor.server.routing.Route
import kz.idl.core.config.AppConfig
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

abstract class BaseController : KoinComponent {
    protected val config by inject<AppConfig>()
    abstract fun register(route: Route, routeName:String)
}