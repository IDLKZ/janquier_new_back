package kz.idl.core.di.plugin

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.origin
import io.ktor.server.plugins.ratelimit.RateLimit
import io.ktor.server.plugins.ratelimit.RateLimitName
import kotlin.time.Duration.Companion.minutes

object RateLimiterZone{
    val AUTH      = RateLimitName("auth")
    val API_GLOBAL = RateLimitName("api_global")
    val API_USER  = RateLimitName("api_user")
    val ADMIN     = RateLimitName("admin")
    val WS        = RateLimitName("ws")
}

fun Application.configureRateLimit() {
    install(RateLimit) {

        // ── Логин / регистрация ───────────────────────────────────────────────
        register(RateLimiterZone.AUTH) {
            rateLimiter(limit = 10, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteAddress }
        }

        // ── Публичные API (гости) ─────────────────────────────────────────────
        register(RateLimiterZone.API_GLOBAL) {
            rateLimiter(limit = 60, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteAddress }
        }

        // ── Авторизованные API ────────────────────────────────────────────────
        register(RateLimiterZone.API_USER) {
            rateLimiter(limit = 200, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteAddress }
        }

        // ── Админка ───────────────────────────────────────────────────────────
        register(RateLimiterZone.ADMIN) {
            rateLimiter(limit = 300, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteAddress }
        }

        // ── WebSocket подключения ─────────────────────────────────────────────
        register(RateLimiterZone.WS) {
            rateLimiter(limit = 10, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteAddress }
        }
    }
}