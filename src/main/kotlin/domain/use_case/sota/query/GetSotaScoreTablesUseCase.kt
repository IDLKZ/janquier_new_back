package kz.idl.domain.use_case.sota.query

import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO
import kz.idl.domain.source.remote.sota.SotaScoreTableRemoteService

class GetSotaScoreTablesUseCase(
    private val remoteService : SotaScoreTableRemoteService
) {
    suspend operator fun invoke(lang:String, seasonId:Long,refresh: Boolean = false): SotaScoreTableResponseDTO{
        return remoteService.getSotaScoreTable(lang,seasonId,refresh)
    }
}