package kz.idl.domain.source.cache.kff_api

import kz.idl.domain.dto.kff_api.KffNationalLeagueDTO

interface KffNationalLeagueCafCache {
    fun generateKey(locale: String): String
    fun get(key:String): List<KffNationalLeagueDTO>?
    fun set(key:String,value:List<KffNationalLeagueDTO>)
    fun remove(key:String)
}