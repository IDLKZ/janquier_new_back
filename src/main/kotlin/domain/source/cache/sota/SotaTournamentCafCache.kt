package kz.idl.domain.source.cache.sota

import kz.idl.domain.dto.sota.SotaTournamentDTO
import kz.idl.infrastructure.filter.sota.SotaTournamentFilter

interface SotaTournamentCafCache {
    fun saveTournaments(key:String,dtos: List<SotaTournamentDTO>)
    fun removeTournaments(key:String)
    fun getTournaments(key:String) : List<SotaTournamentDTO>?

    fun generateToken(filter: SotaTournamentFilter, lang:String): String
}