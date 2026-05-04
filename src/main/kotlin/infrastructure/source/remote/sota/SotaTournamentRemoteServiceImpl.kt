package kz.idl.infrastructure.source.remote.sota

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import jakarta.validation.Validator
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.core.shared.utils.SharedValidator
import kz.idl.domain.dto.sota.SotaTournamentDTO
import kz.idl.domain.dto.sota.SotaTournamentResponseDTO
import kz.idl.domain.source.cache.sota.SotaTournamentCafCache
import kz.idl.domain.source.remote.sota.SotaTokenRemoteService
import kz.idl.domain.source.remote.sota.SotaTournamentRemoteService
import kz.idl.infrastructure.filter.sota.SotaTournamentFilter

class SotaTournamentRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val validator: Validator,
    private val cache: SotaTournamentCafCache,
    private val httpClient: HttpClient,
    private val sotaTokenService: SotaTokenRemoteService,
) : BaseSotaRemoteService(), SotaTournamentRemoteService {

    override suspend fun getTournaments(
        lang: String,
        filter: SotaTournamentFilter
    ): List<SotaTournamentDTO> {
        if(filter.country == null){
            filter.country = appConfig.sota.kzCountryId
        }
        if (filter.useFreshData == true) {
            return remoteCall(filter, lang).results
        }
        val cacheKey = cache.generateToken(filter, lang)
        val cached = cache.getTournaments(cacheKey)
        if (!cached.isNullOrEmpty()) {
            return cached
        }
        return remoteCall(filter, lang).results
    }

    private suspend fun remoteCall(
        filter: SotaTournamentFilter,
        lang: String
    ): SotaTournamentResponseDTO = logRemote(
        clazz = this::class.java,
        method = "remoteCall",
        url = appConfig.sota.tournamentUrl
    ) {
        handleErrors {
            val cacheKey = cache.generateToken(filter, lang)
            SharedValidator.commonValidate(validator, filter)

            val response = httpClient.get(appConfig.sota.tournamentUrl) {
                header(HttpHeaders.Authorization, "Bearer ${sotaTokenService.getSotaToken(refresh = false).access}")
                header(HttpHeaders.AcceptLanguage, lang)
                with(filter) { applyParameters() }
            }.body<SotaTournamentResponseDTO>()

            if (response.results.isNotEmpty()) {
                cache.saveTournaments(cacheKey, response.results)
            }

            response
        }
    }
}
