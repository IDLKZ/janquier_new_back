package kz.idl.core.shared.utils

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import kotlin.reflect.full.memberProperties

/**
 * Автоматически добавляет все ненулевые свойства объекта в параметры запроса.
 * Преобразует camelCase в snake_case (например, pageSize -> page_size).
 */
fun HttpRequestBuilder.applyFilterParams(filter: Any) {
    filter::class.memberProperties.forEach { prop ->
        val value = prop.getter.call(filter)
        if (value != null) {
            val snakeCaseName = prop.name.replace(Regex("([a-z])([A-Z])")) {
                "${it.groupValues[1]}_${it.groupValues[2].lowercase()}"
            }
            parameter(snakeCaseName, value.toString())
        }
    }
}