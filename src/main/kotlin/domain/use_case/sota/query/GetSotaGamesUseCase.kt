package kz.idl.domain.use_case.sota.query

import kz.idl.domain.dto.sota.SotaGameDTO
import kz.idl.domain.source.remote.sota.SotaGamesRemoteService
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameFilter

class GetSotaGamesUseCase(
    private val remoteService: SotaGamesRemoteService
) {
    suspend operator fun invoke(lang:String, filter: SotaGameFilter, refresh: Boolean = false):List<SotaGameDTO>{
        return remoteService.getGames(lang,filter,refresh)
    }
}