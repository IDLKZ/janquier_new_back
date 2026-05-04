package kz.idl.domain.dto.role

import com.github.slugify.Slugify
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.serializers.LocalDateTimeIso8601Serializer
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.BaseCreateDTO
import kz.idl.domain.dto.BaseOneCreateDTO
import kz.idl.domain.dto.BaseUpdateDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

@Serializable
data class RoleDTO(
    val id : Long,
    val titleRu:String,
    val titleKk:String? = null,
    val titleEn:String? = null,
    val descriptionRu:String? = null,
    val descriptionKk:String? = null,
    val descriptionEn:String? = null,
    val value:String,
    val isActive:Boolean,
    val canRegister:Boolean,
    val isSystem:Boolean,
    val isAdministrative:Boolean,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class RoleWithPermissionsDTO(
    val id : Long,
    val titleRu:String,
    val titleKk:String? = null,
    val titleEn:String? = null,
    val descriptionRu:String? = null,
    val descriptionKk:String? = null,
    val descriptionEn:String? = null,
    val value:String,
    val isActive:Boolean,
    val canRegister:Boolean,
    val isSystem:Boolean,
    val isAdministrative:Boolean,
    val permissions: List<PermissionDTO>? = null,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class RoleUDTO(
    val id: Long,
    val data:RoleCDTO
)


@Serializable
data class RoleCDTO(
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val titleRu: String,
    @field:Size(max = t.VARCHAR_SIZE,message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val titleKk: String? = null,
    @field:Size(max = t.VARCHAR_SIZE,message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val titleEn: String? = null,
    val descriptionRu:String? = null,
    val descriptionKk:String? = null,
    val descriptionEn:String? = null,
    @field:Size(max = t.UNIQUE_VALUE_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    var value: String? = null,
    val isSystem: Boolean? = false,
    val isAdministrative: Boolean? = false,
): BaseCreateDTO<RoleTable>, BaseUpdateDTO<RoleTable>, BaseOneCreateDTO<RoleTable>{
    val resolvedValue: String
        get() = value?.takeIf { it.isNotBlank() } ?: generateUniqueValue()
    private fun generateUniqueValue(): String =
        Slugify.builder().underscoreSeparator(true).build().slugify(titleRu)
}