package kz.idl.infrastructure.filter.sota.sota_match

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SotaMatchLineupResponseDTO(
    val result: String,
    val data: SotaMatchLineupDTO
)

@Serializable
data class SotaMatchLineupDTO(
    @SerialName("game_id")
    val gameId: Long,
    val lineups: List<SotaMatchLineupItemDTO>
)

@Serializable
data class SotaMatchLineupItemDTO(
    val id: Int,
    @SerialName("team_id")
    val teamId: Int,
    val name: String,
    @SerialName("is_home")
    val isHome: Boolean,
    val formation: String,
    @SerialName("starting_xi")
    val startingXi: List<SotaPlayerDTO>,
    val substitutes: List<SotaPlayerDTO>
)

@Serializable
data class SotaPlayerDTO(
    val id: Int,
    @SerialName("player_id")
    val playerId: Int,
    val name: String,
    @SerialName("shirt_number")
    val shirtNumber: Int?,
    val position: String?,
    @SerialName("is_captain")
    val isCaptain: Boolean?
)
