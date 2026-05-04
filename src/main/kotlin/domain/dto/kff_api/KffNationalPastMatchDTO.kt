package kz.idl.domain.dto.kff_api
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KffNationalPastMatchResponseDTO(
    val success: Boolean,
    val code: Int,
    val data: List<KffNationalPastMatchDTO>
)

@Serializable
data class KffNationalPastMatchDTO(
    val id: Long,
    @SerialName("started_at")
    val startedAt: String?,
    @SerialName("team1_score")
    val team1Score: Int?,
    @SerialName("team2_score")
    val team2Score: Int?,
    val tour: Int?,
    val protocol: String?,
    @SerialName("started_at_ts")
    val startedAtTs: Long?,
    val team1: KffNationalPastMatchTeamDTO,
    val team2: KffNationalPastMatchTeamDTO,
    val championship:KffNationalPastChampionshipDTO?
)


@Serializable
data class KffNationalPastMatchTeamDTO(
    val id: Long,
    val title: String,
    val image: KffNationalPastTeamImageDTO?
)

@Serializable
data class KffNationalPastTeamImageDTO(
    val original: String?,
    val square: String?,
    val thumb: String?,
    val avatar: String?,
    val content: String?,
)

@Serializable
data class KffNationalPastChampionshipDTO(
    val id: Long,
    val title: String,
)
