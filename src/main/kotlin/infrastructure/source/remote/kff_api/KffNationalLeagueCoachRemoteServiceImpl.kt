package kz.idl.infrastructure.source.remote.kff_api

import kz.idl.domain.source.remote.kff_api.KffNationalLeagueCoachRemoteService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.domain.dto.kff_api.KffNationalLeagueCoachDTO
import kz.idl.domain.dto.kff_api.KffNationalLeagueCoachResponseDTO
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCoachCafCache

class KffNationalLeagueCoachRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val httpClient: HttpClient,
    private val caffeine: KffNationalLeagueCoachCafCache
): BaseKffRemoteService(), KffNationalLeagueCoachRemoteService {

    override suspend fun get(
        locale: String,
        leagueId: Long,
        refresh: Boolean
    ): List<KffNationalLeagueCoachDTO> {
        val key = caffeine.generateToken(locale,leagueId)
        val data = caffeine.get(key)
        if(refresh || data == null){
            caffeine.remove(key)
            return remote(locale,leagueId)
        }
        return data
    }

    private suspend fun remote(
        locale: String,
        leagueId: Long
    ): List<KffNationalLeagueCoachDTO> = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.kffApi.leagueCoaches
    ){
        handleErrors{
            val key = caffeine.generateToken(locale,leagueId)
            val baseUrl = appConfig.kffApi.leagueCoaches
            val url = baseUrl.replace("{leagueId}", leagueId.toString())
            val response = httpClient.get(url){
                contentType(ContentType.Application.Json)
                header(HttpHeaders.AcceptLanguage, locale)
            }.body<KffNationalLeagueCoachResponseDTO>()
            caffeine.set(key, response.data)
            response.data
        }
    }


}