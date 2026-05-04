package kz.idl.domain.source.remote.kff_api

import kz.idl.domain.dto.kff_api.KffNationalFutureMatchDTO

interface KffNationalFutureLeagueRemoteService {
    suspend fun get(locale: String, leagueId: Long, refresh: Boolean) : List<KffNationalFutureMatchDTO>
}