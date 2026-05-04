package kz.idl.domain.dto.sota

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SotaTokenDTO(
    val refresh: String,
    val access: String,
    @SerialName("multi_token")
    val multiToken: String,
)
