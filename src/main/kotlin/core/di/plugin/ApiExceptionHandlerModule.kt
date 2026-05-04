package kz.idl.core.di.plugin
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kz.idl.core.config.AppConfig
import kz.idl.core.config.AppStatus
import kz.idl.core.failures.ApiBaseException
import kz.idl.core.shared.utils.ApiCommonResponse
import kz.idl.core.shared.utils.ApiResponseError
import kz.idl.core.shared.utils.EmptyData

fun Application.configureApiExceptionHandler(config: AppConfig) {
    install(StatusPages) {
        // В configureApiExceptionHandler
        status(HttpStatusCode.TooManyRequests) { call, cause ->
            val locale = call.locale
            val retryAfter = call.response.headers["Retry-After"] ?: "60"
            call.respond(
                status = HttpStatusCode.TooManyRequests,
                message  = ApiCommonResponse(
                    message = null,
                    data    = EmptyData(),
                    code    = 429,
                    error   = ApiResponseError(
                        innerCode       = 429,
                        message         = "Слишком много запросов. Повторите через $retryAfter сек.",
                        detail          = null,
                        validationError = null,
                        errorTrace      = null  // не показываем — это не баг
                    )
                ),
            )
        }
        exception<ApiBaseException> { call, cause ->
            val locale = call.locale
            call.respond(
                HttpStatusCode.fromValue(cause.statusCode),
                ApiCommonResponse(
                    message = null,
                    data = EmptyData(),
                    code = cause.statusCode,
                    error = ApiResponseError(
                        innerCode = cause.innerCode,
                        message = cause.getResolvedMessage(locale),
                        detail = cause.detail,
                        validationError = cause.getResolvedValidationErrors(locale),
                        errorTrace = if(config.ktor.status == AppStatus.DEV || config.ktor.status == AppStatus.STAGE) cause.stackTraceToString() else null,
                    )
                )
            )
        }
        exception<Exception> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                ApiCommonResponse(
                    message = null,
                    data = EmptyData(),
                    code = 500,
                    error = ApiResponseError(
                        innerCode = 500,
                        message = cause.message,
                        detail = cause.message,
                        validationError = null,
                        errorTrace = if(config.ktor.status == AppStatus.DEV || config.ktor.status == AppStatus.STAGE) cause.stackTraceToString() else null,
                    )
                )
            )
        }
    }
}