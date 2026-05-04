package kz.idl.domain.source.cache.sota

import kz.idl.infrastructure.filter.sota.sota_match.SotaTeamStatsResponseDTO

interface SotaTeamStatsCafCache {
    fun get(key: String): SotaTeamStatsResponseDTO?
    fun set(key: String, dto: SotaTeamStatsResponseDTO)
    fun invalidate(key: String)
    fun generateToken(lang: String, gameId: String): String
}
