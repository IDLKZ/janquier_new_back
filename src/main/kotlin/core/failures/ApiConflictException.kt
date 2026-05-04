package kz.idl.core.failures

import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class ApiConflictException(
    messageKey: String = SharedLocalizedKeys.ErrorConflictMessage,
    vararg args: Any
) : ApiBaseException(409, 409, LocalizedMessage(messageKey, args))