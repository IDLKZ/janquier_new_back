package kz.idl.domain.use_case.sota.query

import kz.idl.domain.source.remote.sota.SotaPlayerStatsRemoteService
import kz.idl.infrastructure.filter.sota.sota_match.SotaPlayerStatsResponseDTO

class GetSotaPlayerStatsUseCase(
    private val remoteService: SotaPlayerStatsRemoteService
) {
    suspend operator fun invoke(lang: String, gameId: String, refresh: Boolean = false): SotaPlayerStatsResponseDTO {
        return remoteService.getSotaPlayerStats(lang, gameId, refresh)
    }
}
