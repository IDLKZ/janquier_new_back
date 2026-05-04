package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffNationalNewsResponseDTO
import kz.idl.domain.source.remote.kff_api.KffNationalNewsRemoteService
import kz.idl.infrastructure.filter.kff_api.KffNationalNewsFilter

class GetKffNationalNewsUseCase(
    private val remoteService: KffNationalNewsRemoteService
) {
    suspend operator fun invoke(locale: String, filter: KffNationalNewsFilter): KffNationalNewsResponseDTO {
        return remoteService.get(locale, filter)
    }
}
