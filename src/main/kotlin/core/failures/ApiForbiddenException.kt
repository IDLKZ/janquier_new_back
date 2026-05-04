package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiForbiddenException (
    messageKey: String = SharedLocalizedKeys.ErrorForbiddenMessage,
    vararg args: Any,
    innerCode: Int = 403,
    errorCode: Int = 403,
    detail: String? = null
) : ApiBaseException(403, innerCode, LocalizedMessage(messageKey, args), detail)