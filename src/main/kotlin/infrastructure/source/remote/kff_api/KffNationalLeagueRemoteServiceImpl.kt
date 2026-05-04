package kz.idl.infrastructure.source.remote.kff_api

import kz.idl.domain.source.remote.kff_api.KffNationalLeagueRemoteService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.domain.dto.kff_api.KffNationalLeagueDTO
import kz.idl.domain.dto.kff_api.KffNationalLeagueResponseDTO
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCafCache

class KffNationalLeagueRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val httpClient: HttpClient,
    private val caffeine: KffNationalLeagueCafCache,
):  BaseKffRemoteService(),KffNationalLeagueRemoteService {


    override suspend fun get(
        locale: String,
        refresh: Boolean
    ): List<KffNationalLeagueDTO> {
        val key = caffeine.generateKey(locale)
        val data = caffeine.get(key)
        if(refresh || data == null) {
            caffeine.remove(key)
            return remote(locale)
        }
        else{
            return data
        }
    }

    private suspend fun remote(locale:String) = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.kffApi.nationalLeagues
    ){
        handleErrors {
            val key = caffeine.generateKey(locale)
            val url = appConfig.kffApi.nationalLeagues
            val response = httpClient.get(url){
                contentType(ContentType.Application.Json)
                header(HttpHeaders.AcceptLanguage, locale)
            }.body<KffNationalLeagueResponseDTO>()
            caffeine.set(key,response.data)
            response.data
        }
    }
}