package kz.idl.domain.source.cache.kff_api

import kz.idl.domain.dto.kff_api.KffNationalPlayerDTO


interface KffNationalLeaguePlayerCafCache {
    fun generateToken(locale: String, leagueId: Long) : String
    fun get(key:String) : List<KffNationalPlayerDTO>?
    fun set(key:String, value: List<KffNationalPlayerDTO>)
    fun remove(key:String)
}