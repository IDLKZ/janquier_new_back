package kz.idl.domain.dto.sota

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SotaCountryDTO(
    val id: Long,
    val name: String,
    @SerialName("flag_name")
    val flagName: String,
    val code: String,
)
