package kz.idl.domain.source.remote.sota

import kz.idl.infrastructure.filter.sota.sota_match.SotaMatchLineupResponseDTO

interface SotaMatchLineupRemoteService {
    suspend fun getSotaMatchLineup(lang: String, gameId: String, refresh: Boolean): SotaMatchLineupResponseDTO
}
