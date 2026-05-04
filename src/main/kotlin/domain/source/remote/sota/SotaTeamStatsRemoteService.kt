package kz.idl.domain.source.remote.sota

import kz.idl.infrastructure.filter.sota.sota_match.SotaTeamStatsResponseDTO

interface SotaTeamStatsRemoteService {
    suspend fun getSotaTeamStats(lang: String, gameId: String, refresh: Boolean): SotaTeamStatsResponseDTO
}
