package kz.idl.domain.dto.meta

import kotlinx.serialization.Serializable

@Serializable
data class MetaDataDTO(
    val deviceName: String? = null,
    val deviceOs: String? = null,
    val deviceType: String? = null,
    val browser: String? = null,
    val ipAddress: String? = null,
    val userAgent: String? = null,
    val country: String? = null,
    val city: String? = null
)