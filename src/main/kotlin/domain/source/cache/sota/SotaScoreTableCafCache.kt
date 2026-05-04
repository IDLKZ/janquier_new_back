package kz.idl.domain.source.cache.sota

import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableItemDTO
import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO

interface SotaScoreTableCafCache {
    fun get(key:String): SotaScoreTableResponseDTO?
    fun set(key:String, dto: SotaScoreTableResponseDTO)
    fun invalidate(key:String)
    fun generateToken(lang:String, seasonId:Long):String
}