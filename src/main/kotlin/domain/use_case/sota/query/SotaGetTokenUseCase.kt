package kz.idl.domain.use_case.sota.query

import kz.idl.domain.dto.sota.SotaTokenDTO
import kz.idl.domain.source.remote.sota.SotaTokenRemoteService

class SotaGetTokenUseCase(
    private val sotaTokenRemoteService: SotaTokenRemoteService,
) {
    operator suspend fun invoke(refresh:Boolean = false): SotaTokenDTO{
        return sotaTokenRemoteService.getSotaToken(refresh)
    }
}