package kz.idl.infrastructure.source.remote.sota

import kz.idl.domain.source.cache.sota.SotaMatchLineupCafCache
import kz.idl.domain.source.remote.sota.SotaMatchLineupRemoteService
import kz.idl.infrastructure.filter.sota.sota_match.SotaMatchLineupResponseDTO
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

class SotaMatchLineupRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val sotaMatchLineupCaffeine: SotaMatchLineupCafCache,
    private val sotaTokenRemoteService: SotaTokenRemoteService,
    private val sotaHttpClient: HttpClient
) : BaseSotaRemoteService(), SotaMatchLineupRemoteService {

    override suspend fun getSotaMatchLineup(
        lang: String,
        gameId: String,
        refresh: Boolean
    ): SotaMatchLineupResponseDTO {
        val caffKey = sotaMatchLineupCaffeine.generateToken(lang, gameId)
        val data = sotaMatchLineupCaffeine.get(caffKey)
        if (refresh || data == null) {
            return remote(lang, gameId)
        } else {
            return data
        }
    }

    private suspend fun remote(lang: String, gameId: String): SotaMatchLineupResponseDTO = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.sota.gameLineup.replace("{gameId}", gameId)
    ) {
        handleErrors {
            val caffKey = sotaMatchLineupCaffeine.generateToken(lang, gameId)
            val response = sotaHttpClient.get(appConfig.sota.gameLineup.replace("{gameId}", gameId)) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${sotaTokenRemoteService.getSotaToken(refresh = false).access}")
                header(HttpHeaders.AcceptLanguage, lang)
            }.body<SotaMatchLineupResponseDTO>()
            sotaMatchLineupCaffeine.set(caffKey, response)
            response
        }
    }
}
