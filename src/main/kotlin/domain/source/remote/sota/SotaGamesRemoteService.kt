package kz.idl.domain.source.remote.sota
import kz.idl.domain.dto.sota.SotaGameDTO
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameFilter

interface SotaGamesRemoteService {
    suspend fun getGames(lang:String, filter: SotaGameFilter,refresh: Boolean): List<SotaGameDTO>
}