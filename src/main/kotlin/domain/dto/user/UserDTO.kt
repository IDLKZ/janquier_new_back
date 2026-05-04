package kz.idl.domain.dto.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Past
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.serializers.LocalDateTimeIso8601Serializer
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.user.UserTable
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.core.shared.constrained.ValidationConstraints
import kz.idl.domain.dto.BaseCreateDTO
import kz.idl.domain.dto.BaseOneCreateDTO
import kz.idl.domain.dto.BaseUpdateDTO
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.dto.role.RoleWithPermissionsDTO
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

@Serializable
data class UserDTO(
    val id : Long,
    val roleId: Long?,
    val imageId: Long? = null,
    val firstName: String,
    val lastName: String,
    val patronymic: String? = null,
    val username: String,
    val phone: String,
    val email: String,
    val sex: Int? = null,
    val iin: String? = null,
    val birthDate: LocalDate? = null,
    val passwordHash: String? = null,
    val isActive: Boolean,
    val isVerified: Boolean,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class UserRDTO(
    val id : Long,
    val roleId: Long?,
    val imageId: Long? = null,
    val firstName: String,
    val lastName: String,
    val patronymic: String? = null,
    val username: String,
    val phone: String,
    val email: String,
    val sex: Int? = null,
    val iin: String? = null,
    val birthDate: LocalDate? = null,
    val isActive: Boolean,
    val isVerified: Boolean,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class UserWithRelationsDTO(
    val id : Long,
    val roleId: Long?,
    val imageId: Long? = null,
    val firstName: String,
    val lastName: String,
    val patronymic: String? = null,
    val username: String,
    val phone: String,
    val email: String,
    val sex: Int? = null,
    val iin: String? = null,
    val birthDate: LocalDate? = null,
    val isActive: Boolean,
    val isVerified: Boolean,
    val role: RoleWithPermissionsDTO? = null,
    val image: FileDTO? = null,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class UserUDTO(
    val id: Long,
    val data: UserCDTO,
)

@Serializable
data class UserCDTO(
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    val roleId: Long,
    var imageId: Long? = null,
    val firstName: String,
    val lastName: String,
    val patronymic: String? = null,
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    @field:Pattern(regexp = ValidationConstraints.LOGIN_REGEX, message = SharedLocalizedKeys.ValidationLoginPatternMessage)
    val username: String,
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    @field:Pattern(regexp = ValidationConstraints.PHONE_PARTIAL_REGEX, message = SharedLocalizedKeys.ValidationPhonePatternMessage)
    val phone: String,
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    @field:Email(message = SharedLocalizedKeys.ValidationEmailFormatMessage)
    val email: String,
    val sex: Int? = null,
    @field:Pattern(regexp = ValidationConstraints.IIN_REGES, message = SharedLocalizedKeys.ValidationIinPatternMessage)
    val iin: String? = null,
    val birthDate: LocalDate? = null,
    var passwordHash: String? = null,
    val isActive: Boolean = false,
    val isVerified: Boolean = false,
):BaseCreateDTO<UserTable>, BaseUpdateDTO<UserTable>, BaseOneCreateDTO<UserTable>
