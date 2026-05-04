package kz.idl.domain.source.cache.sota

import kz.idl.infrastructure.filter.sota.sota_match.SotaMatchLineupResponseDTO

interface SotaMatchLineupCafCache {
    fun get(key: String): SotaMatchLineupResponseDTO?
    fun set(key: String, dto: SotaMatchLineupResponseDTO)
    fun invalidate(key: String)
    fun generateToken(lang: String, gameId: String): String
}
