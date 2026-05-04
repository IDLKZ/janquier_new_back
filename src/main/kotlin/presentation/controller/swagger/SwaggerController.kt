package kz.idl.presentation.controller.swagger

import io.github.smiley4.ktoropenapi.openApi
import io.github.smiley4.ktorswaggerui.swaggerUI
import io.ktor.server.auth.authenticate
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.di.plugin.AUTH_SWAGGER
import kz.idl.presentation.controller.BaseController

class SwaggerController : BaseController() {
    override fun register(route: Route,routeName:String) {
        if(!config.swagger.enabled) return
        route.authenticate(AUTH_SWAGGER) {
            route.route(config.swagger.openApiPath) { openApi() }
            route.route(config.swagger.path) { swaggerUI("/${config.swagger.openApiPath}") }
        }
    }
}