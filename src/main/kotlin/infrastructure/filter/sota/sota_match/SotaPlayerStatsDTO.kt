package kz.idl.infrastructure.filter.sota.sota_match

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SotaPlayerStatsResponseDTO(
    val result: String,
    val data: SotaPlayerStatsDTO
)

@Serializable
data class SotaPlayerStatsDTO(
    @SerialName("latest_update_date_time")
    val latestUpdateDateTime: String?,
    val players: List<SotaPlayerStatsItemDTO>
)

@Serializable
data class SotaPlayerStatsItemDTO(
    val id: String,
    val team: String,
    val number: Int,
    @SerialName("first_name")
    val firstName: String,
    @SerialName("last_name")
    val lastName: String,
    val stats: SotaPlayerStatsDataDTO
)

@Serializable
data class SotaPlayerStatsDataDTO(
    val shot: Int,
    @SerialName("shots_on_goal")
    val shotsOnGoal: Int?,
    @SerialName("shots_off_goal")
    val shotsOffGoal: Int?,
    val foul: Int?,
    @SerialName("yellow_cards")
    val yellowCards: Int?,
    @SerialName("red_cards")
    val redCards: Int?,
    val pass: Int,
    val offside: Int?,
    val corner: Int?,
    val duel: Int?,
    val tackle: Int?
)
