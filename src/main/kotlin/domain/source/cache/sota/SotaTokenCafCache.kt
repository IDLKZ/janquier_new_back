package kz.idl.domain.source.cache.sota

import kz.idl.domain.dto.sota.SotaTokenDTO

interface SotaTokenCafCache {
    fun getSotaToken(): SotaTokenDTO?
    fun saveSotaToken(dto: SotaTokenDTO)
    fun removeSotaToken()
}