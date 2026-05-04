package kz.idl.core.di.plugin

import io.ktor.server.application.*
import io.ktor.server.auth.*
import kz.idl.core.config.AppConfig

/** Basic Auth для Swagger UI */
const val AUTH_SWAGGER = "auth-swagger"

/** JWT для API — подключается позже */
const val AUTH_JWT = "auth-jwt"

/**
 * Регистрирует провайдеры аутентификации.
 *
 * Текущее состояние:
 * - [AUTH_SWAGGER] — Basic Auth, защищает Swagger UI
 * - [AUTH_JWT]     — JWT Bearer, подключается позже
 */
fun Application.configureRouteSecurity(appConfig: AppConfig) {
    val swaggerConfig = appConfig.swagger

    install(Authentication) {

        // ── Swagger Basic Auth ────────────────────────────────────────
        basic(AUTH_SWAGGER) {
            realm = "Swagger UI"
            validate { credentials ->
                if (!swaggerConfig.authEnabled) {
                    // auth отключён в конфиге — пропускаем всех
                    return@validate UserIdPrincipal(credentials.name)
                }
                if (
                    credentials.name     == swaggerConfig.username &&
                    credentials.password == swaggerConfig.password
                ) {
                    UserIdPrincipal(credentials.name)
                } else null
            }
        }

        // ── JWT — placeholder, реализация позже ──────────────────────
        bearer(AUTH_JWT) {
            authenticate { _ -> null }
        }
    }
}