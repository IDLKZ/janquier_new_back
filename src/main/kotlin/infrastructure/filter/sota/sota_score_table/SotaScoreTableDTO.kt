package kz.idl.infrastructure.filter.sota.sota_score_table

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SotaScoreTableResponseDTO(
    val result: String,
    val data: SotaScoreTableDTO
)

@Serializable
data class SotaScoreTableDTO(
    @SerialName("latest_update_date_time")
    val latestUpdateDateTime: String,
    val table: List<SotaScoreTableItemDTO>
)

@Serializable
data class SotaScoreTableItemDTO(
    val id: Int,
    val name: String,
    val logo: String,
    val rg: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goals: String,
    val points: Int,
    val matches: Int
)