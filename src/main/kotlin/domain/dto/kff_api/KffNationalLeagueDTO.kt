package kz.idl.domain.dto.kff_api

import kotlinx.serialization.Serializable

///api/leagues - Результат

@Serializable
data class KffNationalLeagueResponseDTO(
    val success: Boolean,
    val code: Int,
    val data : List<KffNationalLeagueDTO>
)

@Serializable
data class KffNationalLeagueDTO(
    val id : Long,
    val section: String,
    val slug: String,
    val title: String,
)