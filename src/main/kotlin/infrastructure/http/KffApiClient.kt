package kz.idl.infrastructure.http

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kz.idl.core.config.AppConfig
import kz.idl.core.config.AppStatus
import org.slf4j.LoggerFactory
import kotlin.time.Duration.Companion.seconds

class KffApiClient(
    private val appConfig: AppConfig,
) {
    private val log = LoggerFactory.getLogger(KffApiClient::class.java)

    fun create() : HttpClient {
        return HttpClient(CIO) {
            defaultRequest {
                url(appConfig.kffApi.baseUrl)
            }
            //Json
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    coerceInputValues = true
                })
            }
            //Bearer & Refresh
            install(Auth) {
                bearer {
                    loadTokens {
                        BearerTokens(
                            accessToken = appConfig.kffApi.bearerToken,
                            refreshToken = null
                        )
                    }
                }
            }
            install(HttpTimeout) {
                val totalMillis = appConfig.kffApi.timeoutSeconds.seconds.inWholeMilliseconds
                requestTimeoutMillis = totalMillis
                connectTimeoutMillis = totalMillis / 3
                socketTimeoutMillis = totalMillis
            }

            if (appConfig.ktor.status == AppStatus.DEV || appConfig.ktor.status == AppStatus.STAGE) {
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            log.debug(message)
                        }
                    }
                    level = LogLevel.INFO
                }
            }

            install(HttpRequestRetry) {
                retryOnServerErrors(maxRetries = 3)
                exponentialDelay()
                modifyRequest { it.headers.append("X-Retry-Count", retryCount.toString()) }
            }
        }

    }

}