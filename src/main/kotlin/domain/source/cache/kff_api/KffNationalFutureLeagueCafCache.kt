package kz.idl.domain.source.cache.kff_api

import kz.idl.domain.dto.kff_api.KffNationalFutureMatchDTO

interface KffNationalFutureLeagueCafCache {
    fun generateToken(locale:String, leagueId:Long):String
    fun get(key:String): List<KffNationalFutureMatchDTO>?
    fun set(key:String, value:List<KffNationalFutureMatchDTO>)
    fun remove(key:String)
}