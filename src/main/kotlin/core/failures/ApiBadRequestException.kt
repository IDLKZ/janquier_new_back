package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiBadRequestException(
    messageKey: String = SharedLocalizedKeys.ErrorBadRequestMessage,
    vararg args: Any,
    innerCode:Int? = 400,
): ApiBaseException(statusCode = 400, innerCode = innerCode, LocalizedMessage(messageKey, args))