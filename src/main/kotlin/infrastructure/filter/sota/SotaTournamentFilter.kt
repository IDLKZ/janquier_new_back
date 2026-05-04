package kz.idl.infrastructure.filter.sota

import io.ktor.client.request.HttpRequestBuilder
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import kotlinx.serialization.Serializable
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.core.shared.utils.applyFilterParams

@Serializable
data class SotaTournamentFilter(

    @field:Min(value = 0, message = SharedLocalizedKeys.Companion.ValidationFieldMinSizeMessage)
    var country: Long? = null,

    @field:Size(max = 255, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val games: String? = null,

    @field:Positive(message = SharedLocalizedKeys.Companion.ValidationFieldPositiveMessage)
    val id: Int? = null,

    val isMale: Boolean? = null,
    val my: Boolean? = null,

    @field:Size(max = 255, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val name: String? = null,

    @field:Min(value = 1, message = SharedLocalizedKeys.Companion.ValidationFieldMinSizeMessage)
    val page: Int? = 1,

    @field:Min(value = 1, message = SharedLocalizedKeys.Companion.ValidationFieldMinSizeMessage)
    @field:Max(value = 100, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val pageSize: Int? = 99,

    @field:Size(max = 255, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val search: String? = null,

    @field:Size(max = 255, message = SharedLocalizedKeys.Companion.ValidationFieldMaxSizeMessage)
    val team: String? = null,

    val useFreshData: Boolean? = false,
) {

    fun HttpRequestBuilder.applyParameters() {
        applyFilterParams(this@SotaTournamentFilter)
    }
}