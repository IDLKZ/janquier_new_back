package kz.idl.domain.dto.sota

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// domain/dto/sota/SotaGameDTO.kt
@Serializable
data class SotaGameDTO(
    val id: String,                          // UUID
    val date: String,                        // "2025-10-26"
    @SerialName("tournament_id")
    val tournamentId: Int,
    @SerialName("home_team")
    val homeTeam: SotaGameTeamDTO,
    @SerialName("away_team")
    val awayTeam: SotaGameTeamDTO,
    val tour: Int,
    @SerialName("has_stats")
    val hasStats: Boolean,
    @SerialName("season_id")
    val seasonId: Int,
    @SerialName("season_name")
    val seasonName: String,
    val visitors: Int? = null               // может быть null
)

@Serializable
data class SotaGameTeamDTO(
    val id: Int,
    val name: String,
    val score: Int
)
