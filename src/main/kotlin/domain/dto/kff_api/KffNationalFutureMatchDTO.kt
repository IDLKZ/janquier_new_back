package kz.idl.domain.dto.kff_api
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KffNationalFutureMatchResponseDTO(
    val success: Boolean,
    val code: Int,
    val data: List<KffNationalFutureMatchDTO>
)

@Serializable
data class KffNationalFutureMatchDTO(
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
    val team1: KffNationalFutureMatchTeamDTO,
    val team2: KffNationalFutureMatchTeamDTO,
    val championship:KffNationalFutureChampionshipDTO?
)


@Serializable
data class KffNationalFutureMatchTeamDTO(
    val id: Long,
    val title: String,
    val image: KffNationalFutureTeamImageDTO?
)

@Serializable
data class KffNationalFutureTeamImageDTO(
    val original: String?,
    val square: String?,
    val thumb: String?,
    val avatar: String?,
    val content: String?,
)

@Serializable
data class KffNationalFutureChampionshipDTO(
    val id: Long,
    val title: String,
)
