package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffNationalPastMatchDTO
import kz.idl.domain.source.remote.kff_api.KffNationalPastLeagueRemoteService

class GetKffNationalPastLeagueUseCase(
    private val remoteService: KffNationalPastLeagueRemoteService
) {
    suspend operator fun invoke(locale: String, leagueId: Long, refresh: Boolean = false): List<KffNationalPastMatchDTO> {
        return remoteService.get(locale, leagueId, refresh)
    }
}
