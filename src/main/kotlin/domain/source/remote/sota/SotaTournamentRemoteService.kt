package kz.idl.domain.source.remote.sota

import kz.idl.domain.dto.sota.SotaTournamentDTO
import kz.idl.infrastructure.filter.sota.SotaTournamentFilter

interface SotaTournamentRemoteService {
    suspend fun getTournaments(lang:String, filter: SotaTournamentFilter): List<SotaTournamentDTO>
}