package kz.idl.domain.source.cache.kff_api

import kz.idl.domain.dto.kff_api.KffNationalLeagueCoachDTO


interface KffNationalLeagueCoachCafCache {
    fun generateToken(locale: String, leagueId: Long) : String
    fun get(key:String) : List<KffNationalLeagueCoachDTO>?
    fun set(key:String, value:List<KffNationalLeagueCoachDTO>)
    fun remove(key:String)
}