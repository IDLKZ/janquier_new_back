package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiUnauthorizedException (
    messageKey: String = SharedLocalizedKeys.ErrorUnauthorizedMessage,
    innerCode: Int = 401,
    statusCode: Int = 401,
    detail: String? = null
):ApiBaseException(statusCode, innerCode, LocalizedMessage(messageKey), detail)