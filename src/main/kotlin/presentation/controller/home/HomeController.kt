package kz.idl.presentation.controller.home

import io.github.smiley4.ktoropenapi.get
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.response.respond
import kz.idl.core.di.plugin.RateLimiterZone
import kz.idl.core.localization.localeFromHeader
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.presentation.controller.BaseController

class HomeController : BaseController() {
    override fun register(route: Route, routeName: String) {
        route.route(routeName) {
            get(
                path = "/",
                builder = {
                    tags("Home")
                    request {
                        withLocaleHeader()
                    }
                    response {
                        okWrapped<String>()
                    }
                }
            ) {
                val lang = call.localeFromHeader()
                call.success(lang.locale.toString().lowercase())
            }

            rateLimit(RateLimiterZone.AUTH) {
                get("/test-limit") {
                    call.respond(mapOf("result" to "Success! You are under the limit."))
                }
            }


        }
    }

}