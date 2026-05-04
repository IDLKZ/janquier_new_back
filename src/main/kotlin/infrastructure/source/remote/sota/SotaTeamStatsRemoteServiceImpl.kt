package kz.idl.infrastructure.source.remote.sota

import kz.idl.domain.source.cache.sota.SotaTeamStatsCafCache
import kz.idl.domain.source.remote.sota.SotaTeamStatsRemoteService
import kz.idl.infrastructure.filter.sota.sota_match.SotaTeamStatsResponseDTO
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

class SotaTeamStatsRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val sotaTeamStatsCaffeine: SotaTeamStatsCafCache,
    private val sotaTokenRemoteService: SotaTokenRemoteService,
    private val sotaHttpClient: HttpClient
) : BaseSotaRemoteService(), SotaTeamStatsRemoteService {

    override suspend fun getSotaTeamStats(
        lang: String,
        gameId: String,
        refresh: Boolean
    ): SotaTeamStatsResponseDTO {
        val caffKey = sotaTeamStatsCaffeine.generateToken(lang, gameId)
        val data = sotaTeamStatsCaffeine.get(caffKey)
        if (refresh || data == null) {
            return remote(lang, gameId)
        } else {
            return data
        }
    }

    private suspend fun remote(lang: String, gameId: String): SotaTeamStatsResponseDTO = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.sota.gameTeams.replace("{gameId}", gameId)
    ) {
        handleErrors {
            val caffKey = sotaTeamStatsCaffeine.generateToken(lang, gameId)
            val response = sotaHttpClient.get(appConfig.sota.gameTeams.replace("{gameId}", gameId)) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${sotaTokenRemoteService.getSotaToken(refresh = false).access}")
                header(HttpHeaders.AcceptLanguage, lang)
            }.body<SotaTeamStatsResponseDTO>()
            sotaTeamStatsCaffeine.set(caffKey, response)
            response
        }
    }
}
