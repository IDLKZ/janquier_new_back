package kz.idl.core.di.plugin

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.cors.routing.CORS
import kz.idl.core.config.AppConfig

fun Application.configureCors(appConfig: AppConfig) {
    val corsConfig = appConfig.cors
    install(CORS) {
        //Allowed Origins
        corsConfig.allowedOrigins.forEach {origin->
            allowHost(
                host   = origin.removePrefix("https://").removePrefix("http://"),
                schemes = if (origin.startsWith("https")) listOf("https") else listOf("http")
            )
        }
        // ── Разрешённые HTTP методы
        corsConfig.allowedMethods.forEach { methodName ->
            allowMethod(HttpMethod.parse(methodName.uppercase()))
        }
        // ── Разрешённые заголовки
        corsConfig.allowedHeaders.forEach { header ->
            allowHeader(header)
        }
        // Стандартные заголовки всегда разрешаем
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.AcceptLanguage)


        // ── Заголовки которые клиент может читать из ответа
        corsConfig.exposedHeaders.forEach { header ->
            exposeHeader(header)
        }
        exposeHeader(HttpHeaders.ContentType)
        exposeHeader("X-Total-Count")

        // ── Cookies и credentials ─────────────────────────────────────────────
        allowCredentials = corsConfig.allowCredentials

        // ── Preflight кэш ─────────────────────────────────────────────────────
        // Браузер не будет делать OPTIONS запрос каждый раз — 1 час кэш
        maxAgeInSeconds = corsConfig.maxAge

    }

}