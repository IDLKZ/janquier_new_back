package kz.idl.domain.openapi

import io.github.smiley4.ktoropenapi.config.ResponsesConfig
import io.ktor.http.HttpStatusCode
import kz.idl.core.shared.utils.ApiCommonResponse
import kz.idl.core.shared.utils.ApiResponseError
import kz.idl.domain.dto.PaginationMetaDTO

/**
 * Набор shortcut-ов для OpenAPI документирования стандартных HTTP ответов.
 * Все ответы обёрнуты в [ApiCommonResponse] — единый конверт для API.
 *
 * Использование:
 * ```
 * get("/tournaments", {
 *     response {
 *         okListWrapped<TournamentDto>()
 *         unauthorizedError()
 *         internalError()
 *     }
 * }) { ... }
 * ```
 */

// ── 2xx Success ───────────────────────────────────────────────────────────────

/** 200 OK — единственный объект */
inline fun <reified T> ResponsesConfig.okWrapped() {
    HttpStatusCode.OK to { body<ApiCommonResponse<T>>() }
}

/** 200 OK — список объектов */
inline fun <reified T> ResponsesConfig.okListWrapped() {
    HttpStatusCode.OK to { body<ApiCommonResponse<List<T>>>() }
}

/** 200 OK — пагинированный список с meta (page, size, total) */
inline fun <reified T> ResponsesConfig.okPaginationWrapped() {
    HttpStatusCode.OK to { body<ApiCommonResponse<PaginationMetaDTO<T>>>() }
}

/** 201 Created — ответ после создания ресурса */
inline fun <reified T> ResponsesConfig.okCreateWrapped() {
    HttpStatusCode.Created to { body<ApiCommonResponse<T>>() }
}

// ── 4xx Client errors ─────────────────────────────────────────────────────────

/** 400 Bad Request — ошибка валидации входных данных */
fun ResponsesConfig.badRequest() {
    HttpStatusCode.BadRequest to {
        body<ApiCommonResponse<ApiResponseError>>()
    }
}

/** 401 Unauthorized — отсутствует или невалидный JWT токен */
fun ResponsesConfig.unauthorizedError() {
    HttpStatusCode.Unauthorized to {
        body<ApiCommonResponse<ApiResponseError>>()
    }
}

// ── 5xx Server errors ─────────────────────────────────────────────────────────

/** 500 Internal Server Error — непредвиденная ошибка сервера */
fun ResponsesConfig.internalError() {
    HttpStatusCode.InternalServerError to {
        body<ApiCommonResponse<ApiResponseError>>()
    }
}