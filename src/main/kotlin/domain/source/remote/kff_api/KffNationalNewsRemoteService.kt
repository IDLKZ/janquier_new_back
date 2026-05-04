package kz.idl.domain.source.remote.kff_api

import kz.idl.domain.dto.kff_api.KffNationalNewsResponseDTO
import kz.idl.infrastructure.filter.kff_api.KffNationalNewsFilter

interface KffNationalNewsRemoteService {
    suspend fun get(locale: String, filter: KffNationalNewsFilter): KffNationalNewsResponseDTO
}