package kz.idl.domain.use_case.sota.query

import kz.idl.domain.dto.sota.SotaTokenDTO
import kz.idl.domain.dto.sota.SotaTournamentDTO
import kz.idl.domain.source.remote.sota.SotaTournamentRemoteService
import kz.idl.infrastructure.filter.sota.SotaTournamentFilter

class SotaTournamentUseCase(
    private val sotaTournamentRemoteService: SotaTournamentRemoteService
) {

    operator suspend fun invoke(lang:String, filter: SotaTournamentFilter): List<SotaTournamentDTO> {
        return sotaTournamentRemoteService.getTournaments(lang, filter)
    }

}