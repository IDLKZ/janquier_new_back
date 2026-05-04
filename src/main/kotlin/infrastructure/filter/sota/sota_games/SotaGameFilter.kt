package kz.idl.infrastructure.filter.sota.sota_games

import io.ktor.client.request.HttpRequestBuilder
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import kotlinx.serialization.Serializable
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.core.shared.utils.applyFilterParams

@Serializable
data class SotaGameFilter(
    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val awayTeamId: Long? = null,

    @field:Pattern(
        regexp = SharedLocalizedKeys.RegExpDateFormatExp,
        message = SharedLocalizedKeys.ValidationFieldDateFormatMessage  // "yyyy-MM-dd"
    )
    val dateFrom: String? = null,

    @field:Pattern(
        regexp = SharedLocalizedKeys.RegExpDateFormatExp,
        message = SharedLocalizedKeys.ValidationFieldDateFormatMessage
    )
    val dateTo: String? = null,

    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val homeTeamId: Long? = null,

    @field:Size(max = 255, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val playerId: String? = null,

    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val seasonId: Long,

    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val tournamentId: Long,

    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val team: Long? = null,

    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val tour: Long? = null,

    @field:Positive(message = SharedLocalizedKeys.ValidationFieldPositiveMessage)
    val tournament: Long? = null,
){
    fun HttpRequestBuilder.applyParameters() {
        applyFilterParams(this@SotaGameFilter)
    }
}
