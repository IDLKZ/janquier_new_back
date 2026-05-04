package kz.idl.infrastructure.source.remote.sota

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.failures.ApiUnauthorizedException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import org.slf4j.LoggerFactory

abstract class BaseSotaRemoteService {

    private val log = LoggerFactory.getLogger(this::class.java)

    protected suspend fun <T> handleErrors(block: suspend () -> T): T {
        return try {
            block()
        } catch (e: ClientRequestException) {
            val status = e.response.status.value
            log.error("SOTA client error status=[$status]", e)
            when (status) {
                400 -> throw ApiBadRequestException(
                    SharedLocalizedKeys.Companion.SerializationErrorBadRequestMessage
                )
                401, 403 -> throw ApiUnauthorizedException(
                    messageKey = SharedLocalizedKeys.Companion.ErrorUnauthorizedMessage,
                    innerCode = 1403
                )
                else -> throw ApiInternalException(
                    SharedLocalizedKeys.Companion.ExternalErrorInternalMessage
                )
            }
        } catch (e: ServerResponseException) {
            log.error("SOTA server error status=[${e.response.status.value}]", e)
            throw ApiInternalException(SharedLocalizedKeys.Companion.ExternalErrorInternalMessage)
        } catch (e: SerializationException) {
            log.error("SOTA serialization error", e)
            throw ApiBadRequestException(SharedLocalizedKeys.Companion.SerializationErrorBadRequestMessage)
        } catch (e: Exception) {
            log.error("SOTA unexpected error type=[${e::class.simpleName}] message=[${e.message}]", e)
            throw ApiInternalException(SharedLocalizedKeys.Companion.ExternalErrorInternalMessage)
        }
    }
}