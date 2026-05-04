package kz.idl.domain.source.cache.sota

import kz.idl.domain.dto.sota.SotaGameDTO
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameFilter

interface SotaGamesCafCache {
    fun get(token:String):List<SotaGameDTO>?
    fun set(token:String, dto: List<SotaGameDTO>)
    fun invalidate(token:String)
    fun generateToken(lang:String, filter: SotaGameFilter):String
}