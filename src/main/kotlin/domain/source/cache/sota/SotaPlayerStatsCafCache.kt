package kz.idl.domain.source.cache.sota

import kz.idl.infrastructure.filter.sota.sota_match.SotaPlayerStatsResponseDTO

interface SotaPlayerStatsCafCache {
    fun get(key: String): SotaPlayerStatsResponseDTO?
    fun set(key: String, dto: SotaPlayerStatsResponseDTO)
    fun invalidate(key: String)
    fun generateToken(lang: String, gameId: String): String
}
