package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffNationalPlayerDTO
import kz.idl.domain.source.remote.kff_api.KffNationalLeaguePlayerRemoteService

class GetKffNationalLeaguePlayerUseCase(
    private val remoteService: KffNationalLeaguePlayerRemoteService
) {
    suspend operator fun invoke(locale: String, leagueId: Long, refresh: Boolean = false): List<KffNationalPlayerDTO> {
        return remoteService.get(locale, leagueId, refresh)
    }
}
