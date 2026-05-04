package kz.idl.infrastructure.source.remote.kff_api

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.failures.ApiUnauthorizedException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import org.slf4j.LoggerFactory

abstract class BaseKffRemoteService {

    private val log = LoggerFactory.getLogger(this::class.java)

    protected suspend fun <T> handleErrors(block: suspend () -> T): T {
        return try {
            block()
        } catch (e: ClientRequestException) {
            val status = e.response.status.value
            log.error("KFF client error status=[$status]", e)
            when (status) {
                400 -> throw ApiBadRequestException(
                    SharedLocalizedKeys.SerializationErrorBadRequestMessage
                )
                401, 403 -> throw ApiUnauthorizedException(
                    messageKey = SharedLocalizedKeys.ErrorUnauthorizedMessage,
                    innerCode = 1403
                )
                else -> throw ApiInternalException(
                    SharedLocalizedKeys.ExternalErrorInternalMessage
                )
            }
        } catch (e: ServerResponseException) {
            log.error("KFF server error status=[${e.response.status.value}]", e)
            throw ApiInternalException(SharedLocalizedKeys.ExternalErrorInternalMessage)
        } catch (e: SerializationException) {
            log.error("KFF serialization error", e)
            throw ApiBadRequestException(SharedLocalizedKeys.SerializationErrorBadRequestMessage)
        } catch (e: Exception) {
            log.error("KFF unexpected error type=[${e::class.simpleName}] message=[${e.message}]", e)
            throw ApiInternalException(SharedLocalizedKeys.ExternalErrorInternalMessage)
        }
    }
}