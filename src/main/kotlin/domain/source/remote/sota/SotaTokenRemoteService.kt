package kz.idl.domain.source.remote.sota

import kz.idl.domain.dto.sota.SotaTokenDTO

interface SotaTokenRemoteService {
    suspend fun getSotaToken(refresh: Boolean): SotaTokenDTO
}