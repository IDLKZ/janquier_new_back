package kz.idl.infrastructure.source.remote.kff_api

import kz.idl.domain.source.remote.kff_api.KffNationalNewsRemoteService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import jakarta.validation.Validator
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger.logRemote
import kz.idl.core.shared.utils.SharedValidator
import kz.idl.domain.dto.kff_api.KffNationalNewsResponseDTO
import kz.idl.infrastructure.filter.kff_api.KffNationalNewsFilter

class KffNationalNewsRemoteServiceImpl(
    private val appConfig: AppConfig,
    private val httpClient: HttpClient,
    private val validator: Validator,
): BaseKffRemoteService(),KffNationalNewsRemoteService {

    override suspend fun get(locale: String,filter: KffNationalNewsFilter): KffNationalNewsResponseDTO {
        SharedValidator.commonValidate(validator, filter)
        return remote(locale,filter)
    }

    private suspend fun remote(locale: String,filter: KffNationalNewsFilter): KffNationalNewsResponseDTO = logRemote(
        clazz = this::class.java,
        method = "remote",
        url = appConfig.kffApi.news
    ){
        handleErrors{
            val url = appConfig.kffApi.news
            val response = httpClient.get(url){
                contentType(ContentType.Application.Json)
                header(HttpHeaders.AcceptLanguage, locale)
                with(filter){applyParameters()}
            }.body<KffNationalNewsResponseDTO>()
            response
        }
    }
}