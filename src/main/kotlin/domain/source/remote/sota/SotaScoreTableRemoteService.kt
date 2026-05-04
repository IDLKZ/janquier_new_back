package kz.idl.domain.source.remote.sota

import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO

interface SotaScoreTableRemoteService {
    suspend fun getSotaScoreTable(lang:String, seasonId:Long,refresh: Boolean): SotaScoreTableResponseDTO
}