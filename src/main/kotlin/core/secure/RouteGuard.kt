package kz.idl.core.secure

import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.routing.Route
import io.ktor.server.routing.intercept
import kz.idl.core.di.plugin.JWT_ACCESS_AUTH
import kz.idl.core.di.plugin.JWT_REFRESH_AUTH
import kz.idl.core.failures.ApiForbiddenException
import kz.idl.core.failures.ApiUnauthorizedException

fun Route.authenticated(build: Route.() -> Unit) {
    authenticate(JWT_ACCESS_AUTH) {
        build()
    }
}

fun Route.authenticatedRefresh(build: Route.() -> Unit) {
    authenticate(JWT_REFRESH_AUTH) {
        build()
    }
}

fun Route.requireRole(vararg roles: String, build: Route.() -> Unit) {
    authenticate(JWT_ACCESS_AUTH) {
        intercept(ApplicationCallPipeline.Call) {
            val principal = call.principal<AppPrincipal>()
                ?: throw ApiUnauthorizedException()
            if (principal.role !in roles) {
                throw ApiForbiddenException()
            }
        }
        build()
    }
}

fun Route.requirePermission(vararg permissions: String, build: Route.() -> Unit) {
    authenticate(JWT_ACCESS_AUTH) {
        intercept(ApplicationCallPipeline.Call) {
            val principal = call.principal<AppPrincipal>()
                ?: throw ApiUnauthorizedException()
            if (permissions.none { it in principal.permissions }) {
                throw ApiForbiddenException()
            }
        }
        build()
    }
}

fun ApplicationCall.appPrincipal(): AppPrincipal =
    principal<AppPrincipal>() ?: throw ApiUnauthorizedException()
