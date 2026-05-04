package kz.idl.infrastructure.source.remote.sota

import kz.idl.domain.dto.sota.SotaGameDTO
import kz.idl.domain.source.cache.sota.SotaGamesCafCache
import kz.idl.domain.source.remote.sota.SotaGamesRemoteService
import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameFilter
import kz.idl.core.config.AppConfig
import kz.idl.domain.source.remote.sota.SotaTokenRemoteService

class SotaGamesRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val caffeine: SotaGamesCafCache,
    private val sotaTokenRemoteService: SotaTokenRemoteService,
    private val sotaHttpClient: HttpClient,
): BaseSotaRemoteService(),SotaGamesRemoteService {
    override suspend fun getGames(
        lang: String,
        filter: SotaGameFilter,
        refresh: Boolean
    ): List<SotaGameDTO> {
        val token = caffeine.generateToken(lang,filter)
        val data = caffeine.get(token)
        if(refresh || data == null) {
            caffeine.invalidate(token)
            return remote(lang,filter)
        }
        else{
            return data
        }
    }

    private suspend fun remote(lang: String, filter: SotaGameFilter): List<SotaGameDTO> = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.sota.gamesUrl
    ) {
        handleErrors {
            val key = caffeine.generateToken(lang,filter)
            val response = sotaHttpClient.get(appConfig.sota.gamesUrl) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${sotaTokenRemoteService.getSotaToken(refresh = false).access}")
                header(HttpHeaders.AcceptLanguage, lang)
                with(filter) { applyParameters() }
            }.body<List<SotaGameDTO>>()
            caffeine.set(key, response)
            response
        }
    }
}
