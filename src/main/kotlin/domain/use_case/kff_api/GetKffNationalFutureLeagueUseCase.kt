package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffNationalFutureMatchDTO
import kz.idl.domain.source.remote.kff_api.KffNationalFutureLeagueRemoteService

class GetKffNationalFutureLeagueUseCase(
    private val remoteService: KffNationalFutureLeagueRemoteService
) {
    suspend operator fun invoke(locale: String, leagueId: Long, refresh: Boolean = false): List<KffNationalFutureMatchDTO> {
        return remoteService.get(locale, leagueId, refresh)
    }
}
