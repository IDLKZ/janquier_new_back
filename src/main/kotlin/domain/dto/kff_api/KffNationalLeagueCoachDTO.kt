package kz.idl.domain.dto.kff_api
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KffNationalLeagueCoachResponseDTO(
    val success: Boolean,
    val code: Int,
    val data: List<KffNationalLeagueCoachDTO>
)

@Serializable
data class KffNationalLeagueCoachDTO(
    val id: Long,
    @SerialName("first_name")
    val firstName: String?,
    @SerialName("last_name")
    val lastName: String?,
    @SerialName("middle_name")
    val middleName: String?,
    val title: String,
    val nationality: String,
    val license: String?,
    val birthday: LocalDate?,
    val description: String?,
    val image: KffNationalLeagueCoachImageDTO?
)

@Serializable
data class KffNationalLeagueCoachImageDTO(
    val original: String?,
    val square: String?,
    val thumb: String?,
    val avatar: String?,
    val content: String?,
)