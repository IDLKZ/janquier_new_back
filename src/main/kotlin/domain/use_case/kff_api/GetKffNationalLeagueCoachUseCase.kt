package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffNationalLeagueCoachDTO
import kz.idl.domain.source.remote.kff_api.KffNationalLeagueCoachRemoteService

class GetKffNationalLeagueCoachUseCase(
    private val remoteService: KffNationalLeagueCoachRemoteService
) {
    suspend operator fun invoke(locale: String, leagueId: Long, refresh: Boolean = false): List<KffNationalLeagueCoachDTO> {
        return remoteService.get(locale, leagueId, refresh)
    }
}
