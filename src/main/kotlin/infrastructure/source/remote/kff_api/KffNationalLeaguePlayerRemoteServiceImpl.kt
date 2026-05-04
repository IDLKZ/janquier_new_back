package kz.idl.infrastructure.source.remote.kff_api

import kz.idl.domain.source.remote.kff_api.KffNationalLeaguePlayerRemoteService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.domain.dto.kff_api.KffNationalPlayerDTO
import kz.idl.domain.dto.kff_api.KffNationalPlayerResponseDTO
import kz.idl.domain.source.cache.kff_api.KffNationalLeaguePlayerCafCache

class KffNationalLeaguePlayerRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val httpClient: HttpClient,
    private val caffeine: KffNationalLeaguePlayerCafCache
): BaseKffRemoteService(), KffNationalLeaguePlayerRemoteService {

    override suspend fun get(
        locale: String,
        leagueId: Long,
        refresh: Boolean
    ): List<KffNationalPlayerDTO> {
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
    ): List<KffNationalPlayerDTO> = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.kffApi.leaguePlayers
    ){
        handleErrors{
            val key = caffeine.generateToken(locale,leagueId)
            val baseUrl = appConfig.kffApi.leaguePlayers
            val url = baseUrl.replace("{leagueId}", leagueId.toString())
            val response = httpClient.get(url){
                contentType(ContentType.Application.Json)
                header(HttpHeaders.AcceptLanguage, locale)
            }.body<KffNationalPlayerResponseDTO>()
            caffeine.set(key, response.data)
            response.data
        }
    }


}