package kz.idl.domain.use_case.kff_api

import kz.idl.domain.dto.kff_api.KffSingleNewsDto
import kz.idl.domain.source.remote.kff_api.KffSingleNewsRemoteService

class GetKffSingleNewsUseCase(
    private val remoteService: KffSingleNewsRemoteService
) {
    suspend operator fun invoke(locale: String, newsId: Long): KffSingleNewsDto {
        return remoteService.get(locale, newsId)
    }
}
