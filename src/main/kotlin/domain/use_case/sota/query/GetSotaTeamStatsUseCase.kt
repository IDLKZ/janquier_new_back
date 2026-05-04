package kz.idl.domain.use_case.sota.query

import kz.idl.domain.source.remote.sota.SotaTeamStatsRemoteService
import kz.idl.infrastructure.filter.sota.sota_match.SotaTeamStatsResponseDTO

class GetSotaTeamStatsUseCase(
    private val remoteService: SotaTeamStatsRemoteService
) {
    suspend operator fun invoke(lang: String, gameId: String, refresh: Boolean = false): SotaTeamStatsResponseDTO {
        return remoteService.getSotaTeamStats(lang, gameId, refresh)
    }
}
