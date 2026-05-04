package kz.idl.domain.use_case.base

import jakarta.validation.Validator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kz.idl.core.failures.ApiValidationException
import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.core.shared.utils.SharedValidator
import org.jetbrains.exposed.v1.jdbc.transactions.experimental.newSuspendedTransaction

abstract class UseCaseTransaction {
    protected suspend fun <T> tx(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        before: (suspend () -> Unit)? = null,
        afterCommit: (suspend () -> Unit)? = null,
        afterRollback: (suspend (Throwable) -> Unit)? = null,
        block: suspend () -> T
    ): T {
        try {
            before?.invoke()

            val result = newSuspendedTransaction(dispatcher) {
                block()
            }

            afterCommit?.invoke()
            return result
        } catch (e: Throwable) {
            afterRollback?.invoke(e)
            throw e
        }
    }

    companion object {
        fun validateDTO(validator: Validator, dto: Any) {
            SharedValidator.commonValidate(validator, dto)
        }
    }
}