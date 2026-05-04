package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiNotFoundException (
    messageKey: String = SharedLocalizedKeys.ErrorNotFoundMessage,
    innerCode: Int = 404,
    errorCode: Int = 404,
    detail: String? = null
): ApiBaseException(404, innerCode, LocalizedMessage(messageKey), detail)