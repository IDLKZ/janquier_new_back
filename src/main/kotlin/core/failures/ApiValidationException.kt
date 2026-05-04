package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiValidationException (
    messageKey: String = SharedLocalizedKeys.ErrorValidationdMessage,
    errors: Map<String, LocalizedMessage>,
    statusCode: Int = 422,
    innerCode: Int = 422,
): ApiBaseException(statusCode, innerCode, LocalizedMessage(messageKey), validationError = errors)