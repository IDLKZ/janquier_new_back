package kz.idl.domain.source.remote.kff_api
import kz.idl.domain.dto.kff_api.KffSingleNewsDto


interface KffSingleNewsRemoteService {
    suspend fun get(locale: String, newsId:Long): KffSingleNewsDto
}