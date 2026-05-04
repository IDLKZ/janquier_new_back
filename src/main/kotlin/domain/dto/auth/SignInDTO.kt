package kz.idl.domain.dto.auth

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.shared.TableFieldSharedConstraints
import kz.idl.core.shared.constrained.SharedLocalizedKeys

@Serializable
data class SignInDTO(
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = TableFieldSharedConstraints.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val login: String,
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = TableFieldSharedConstraints.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val password: String,
)
