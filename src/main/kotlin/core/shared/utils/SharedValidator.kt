package kz.idl.core.shared.utils

import jakarta.validation.Validator
import kz.idl.core.failures.ApiValidationException
import kz.idl.core.localization.LocalizedMessage
import kz.idl.core.shared.constrained.SharedLocalizedKeys

class SharedValidator{
    companion object {
        fun commonValidate(validator: Validator, dto: Any) {
            val violations = validator.validate(dto)
            if (violations.isNotEmpty()) {
                val errors = violations.associate {
                    it.propertyPath.toString() to LocalizedMessage(it.message)
                }
                throw ApiValidationException(
                    SharedLocalizedKeys.ErrorValidationdMessage,
                    errors
                )
            }
        }
    }
}