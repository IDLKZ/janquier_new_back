package kz.idl.infrastructure.source.remote.sota

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.domain.dto.sota.SotaTokenDTO
import kz.idl.domain.source.cache.sota.SotaTokenCafCache
import kz.idl.domain.source.remote.sota.SotaTokenRemoteService

class SotaTokenRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val sotaHttpClient: HttpClient,
    private val sotaTokenCafCache: SotaTokenCafCache,
) :BaseSotaRemoteService(), SotaTokenRemoteService {

    private val mutex = Mutex()

    override suspend fun getSotaToken(refresh: Boolean): SotaTokenDTO {
        return mutex.withLock {
            if (refresh) {
                sotaTokenCafCache.removeSotaToken()
                fetchHttpToken()
            } else {
                sotaTokenCafCache.getSotaToken() ?: fetchHttpToken()
            }
        }
    }

    private suspend fun fetchHttpToken(): SotaTokenDTO = logRemote(
        clazz = this::class.java,
        method = "fetchHttpToken",
        url = appConfig.sota.authApiUrl
    ) {
        handleErrors {
            val response = sotaHttpClient.post(appConfig.sota.authApiUrl) {
                contentType(ContentType.Application.Json)
                setBody(mapOf(
                    "email"    to appConfig.sota.authUsername,
                    "password" to appConfig.sota.authPassword,
                ))
            }.body<SotaTokenDTO>()

            sotaTokenCafCache.saveSotaToken(response)
            response
        }
    }
}
