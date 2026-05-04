package kz.idl.domain.source.cache.kff_api

import kz.idl.domain.dto.kff_api.KffNationalPastMatchDTO


interface KffNationalPastLeagueCafCache {
    fun generateToken(locale:String, leagueId:Long):String
    fun get(key:String): List<KffNationalPastMatchDTO>?
    fun set(key:String, value: List<KffNationalPastMatchDTO>)
    fun remove(key:String)
}