package kz.idl.infrastructure.source.remote.sota

import kz.idl.domain.source.cache.sota.SotaPlayerStatsCafCache
import kz.idl.domain.source.remote.sota.SotaPlayerStatsRemoteService
import kz.idl.infrastructure.filter.sota.sota_match.SotaPlayerStatsResponseDTO
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.domain.source.remote.sota.SotaTokenRemoteService

class SotaPlayerStatsRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val sotaPlayerStatsCaffeine: SotaPlayerStatsCafCache,
    private val sotaTokenRemoteService: SotaTokenRemoteService,
    private val sotaHttpClient: HttpClient
) :BaseSotaRemoteService(), SotaPlayerStatsRemoteService {

    override suspend fun getSotaPlayerStats(
        lang: String,
        gameId: String,
        refresh: Boolean
    ): SotaPlayerStatsResponseDTO {
        val caffKey = sotaPlayerStatsCaffeine.generateToken(lang, gameId)
        val data = sotaPlayerStatsCaffeine.get(caffKey)
        if (refresh || data == null) {
            return remote(lang, gameId)
        } else {
            return data
        }
    }

    private suspend fun remote(lang: String, gameId: String): SotaPlayerStatsResponseDTO = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.sota.gamePlayers.replace("{gameId}", gameId)
    ) {
        handleErrors {
            val token = sotaTokenRemoteService.getSotaToken(refresh = false)
            val caffKey = sotaPlayerStatsCaffeine.generateToken(lang, gameId)
            val response = sotaHttpClient.get(appConfig.sota.gamePlayers.replace("{gameId}", gameId)) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${token.access}")
                header(HttpHeaders.AcceptLanguage, lang)
            }.body<SotaPlayerStatsResponseDTO>()
            sotaPlayerStatsCaffeine.set(caffKey, response)
            response
        }
    }
}
