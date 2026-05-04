package kz.idl.domain.source.remote.kff_api

import kz.idl.domain.dto.kff_api.KffNationalLeagueDTO


interface KffNationalLeagueRemoteService {
    suspend fun get(locale:String, refresh: Boolean): List<KffNationalLeagueDTO>
}