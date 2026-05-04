package kz.idl.infrastructure.source.remote.kff_api

import kz.idl.domain.source.remote.kff_api.KffSingleNewsRemoteService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.domain.dto.kff_api.KffSingleNewsDto
import kz.idl.domain.dto.kff_api.KffSingleNewsResponseDto

class KffSingleNewsRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val httpClient: HttpClient,
): BaseKffRemoteService(), KffSingleNewsRemoteService {

    override suspend fun get(locale: String, newsId: Long): KffSingleNewsDto {
        return remote(locale, newsId)
    }

    private suspend fun remote(locale: String, newsId:Long):KffSingleNewsDto = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.kffApi.newsById.replace("{newsId}", newsId.toString())
    ){
        handleErrors {
            val baseUrl = appConfig.kffApi.newsById
            val url = baseUrl.replace("{newsId}", newsId.toString())
            val response = httpClient.get(url){
                contentType(ContentType.Application.Json)
                header(HttpHeaders.AcceptLanguage, locale)
            }.body<KffSingleNewsResponseDto>()
            response.data
        }
    }
}