package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffNationalLeagueDTO
import kz.idl.domain.source.remote.kff_api.KffNationalLeagueRemoteService

class GetKffNationalLeagueUseCase(
    private val remoteService: KffNationalLeagueRemoteService
) {
    suspend operator fun invoke(locale: String, refresh: Boolean = false): List<KffNationalLeagueDTO> {
        return remoteService.get(locale, refresh)
    }
}
