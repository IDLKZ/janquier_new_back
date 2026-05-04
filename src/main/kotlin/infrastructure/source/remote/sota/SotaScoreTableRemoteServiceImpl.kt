package kz.idl.infrastructure.source.remote.sota

import kz.idl.domain.source.cache.sota.SotaScoreTableCafCache
import kz.idl.domain.source.remote.sota.SotaScoreTableRemoteService
import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO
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

class SotaScoreTableRemoteServiceImpl (
    private val appConfig: AppConfig,
    private val sotaScoreTableCaffeine: SotaScoreTableCafCache,
    private val sotaTokenRemoteService: SotaTokenRemoteService,
    private val sotaHttpClient: HttpClient,
): BaseSotaRemoteService(), SotaScoreTableRemoteService {
    override suspend fun getSotaScoreTable(
        lang: String,
        seasonId: Long,
        refresh: Boolean
    ): SotaScoreTableResponseDTO {
        val caffKey = sotaScoreTableCaffeine.generateToken(lang,seasonId)
        val data = sotaScoreTableCaffeine.get(caffKey)
        if(refresh || data == null) {
            sotaScoreTableCaffeine.invalidate(caffKey)
            return remote(lang, seasonId)
        }
        else{
            return data
        }
    }

    private suspend fun remote(lang:String, seasonId: Long): SotaScoreTableResponseDTO = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.sota.scoreTablesUrl.replace("{seasonId}", seasonId.toString())
    ) {
        handleErrors {
            val caffKey = sotaScoreTableCaffeine.generateToken(lang,seasonId)
            val response = sotaHttpClient.get(appConfig.sota.scoreTablesUrl.replace("{seasonId}", seasonId.toString())) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${sotaTokenRemoteService.getSotaToken(refresh = false).access}")
                header(HttpHeaders.AcceptLanguage, lang)
            }.body<SotaScoreTableResponseDTO>()
            sotaScoreTableCaffeine.set(caffKey, response)
            response
        }
    }
}
