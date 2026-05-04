package kz.idl.domain.dto.sota

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.datetime.LocalDate

@Serializable
data class SotaTournamentResponseDTO(
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<SotaTournamentDTO>
)

@Serializable
data class SotaTournamentDTO(
    val id: Int,
    val name: String,
    val country: SotaTournamentCountryDTO,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("is_international")
    val isInternational: Boolean,
    val image: String? = null,
    @SerialName("show_in_stats")
    val showInStats: Boolean,
    @SerialName("is_male")
    val isMale: Boolean,
    val sport: Int? = null,
    val federation: Int? = null,
    val seasons: List<SotaTournamentSeasonDTO> = emptyList()
)

@Serializable
data class SotaTournamentSeasonDTO(
    val id: Int,
    val name: String,
    @SerialName("start_date")
    val startDate: LocalDate,
    @SerialName("end_date")
    val endDate: LocalDate,
    val teams: List<Int>,
    val tournament: SotaTournamentShortDTO? = null
)

@Serializable
data class SotaTournamentShortDTO(
    val id: Int,
    val name: String,
    val country: String,
    val image: String? = null
)

@Serializable
data class SotaTournamentCountryDTO(
    val id: Int,
    val name: String,
    @SerialName("flag_image")
    val flagImage: String,
    val code: String
)