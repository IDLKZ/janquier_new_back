package kz.idl.infrastructure.filter.kff_api

import io.ktor.client.request.HttpRequestBuilder
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.core.shared.utils.applyFilterParams

data class KffNationalNewsFilter(
    @field:Positive(message = SharedLocalizedKeys.Companion.ValidationFieldPositiveMessage)
    val page:Int? = 1,
    @field:Max(value = 100, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val perPage:Int? = 20,
    @field:Size(max = 255, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val order: String?,
){
    fun HttpRequestBuilder.applyParameters() {
        applyFilterParams(this@KffNationalNewsFilter)
    }
}