package kz.idl.domain.source.remote.sota

import kz.idl.infrastructure.filter.sota.sota_match.SotaPlayerStatsResponseDTO

interface SotaPlayerStatsRemoteService {
    suspend fun getSotaPlayerStats(lang: String, gameId: String, refresh: Boolean): SotaPlayerStatsResponseDTO
}
