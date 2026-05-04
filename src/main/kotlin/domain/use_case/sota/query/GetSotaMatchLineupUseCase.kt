package kz.idl.domain.use_case.sota.query

import kz.idl.domain.source.remote.sota.SotaMatchLineupRemoteService
import kz.idl.infrastructure.filter.sota.sota_match.SotaMatchLineupResponseDTO

class GetSotaMatchLineupUseCase(
    private val remoteService: SotaMatchLineupRemoteService
) {
    suspend operator fun invoke(lang: String, gameId: String, refresh: Boolean = false): SotaMatchLineupResponseDTO {
        return remoteService.getSotaMatchLineup(lang, gameId, refresh)
    }
}
