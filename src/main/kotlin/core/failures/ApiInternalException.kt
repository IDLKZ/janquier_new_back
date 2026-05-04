package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiInternalException (
    messageKey: String = SharedLocalizedKeys.ErrorInternalMessage,
    innerCode: Int = 500,
    errorCode: Int = 500,
    detail: String? = null
) :  ApiBaseException(500, innerCode, LocalizedMessage(messageKey), detail)